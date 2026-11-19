package com.app.archeonotex.data.report

import com.app.archeonotex.domain.report.ReportTemplateData
import com.app.archeonotex.domain.report.TemplateItem
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node
import org.w3c.dom.NodeList
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import java.util.Collections
import java.util.IdentityHashMap
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.OutputKeys
import javax.xml.transform.TransformerFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult
import kotlin.collections.iterator


class ReportTemplateException(message: String) : Exception(message)

data class PhotoSize(val width: Int, val height: Int)

interface PhotoEncoder {
    fun measure(path: String, maxPx: Int): PhotoSize?

    fun encodeJpeg(path: String, maxPx: Int, out: OutputStream)
}

class DocxReportWriter(private val photos: PhotoEncoder) {

    fun write(template: ByteArray, data: ReportTemplateData, out: OutputStream) {
        val entries = readZip(template)
        val session = Session(data, photos)

        val documentXml = entries[DOCUMENT] ?: throw ReportTemplateException("The template does not have $DOCUMENT")
        val doc = parse(documentXml)
        val body = doc.documentElement.childElements().firstOrNull { it.isW("body") }
            ?: throw ReportTemplateException("The template does not have <w:body>")
        session.processSegment(body, body.childElements(), Scope(data.values, data.lists))
        entries[DOCUMENT] = serialize(doc)

        for (name in entries.keys.toList()) {
            if (HEADER_FOOTER.matches(name)) {
                val part = parse(entries.getValue(name))
                session.fillTree(part.documentElement, data.values, imagesAllowed = false)
                entries[name] = serialize(part)
            }
        }

        if (session.missingKeys.isNotEmpty()) {
            throw ReportTemplateException("There are keys in the template that are not in the data: " + session.missingKeys.sorted().joinToString())
        }
        session.addImageRelations(entries)

        val zip = ZipOutputStream(out)
        for ((name, bytes) in entries) {
            zip.putNextEntry(ZipEntry(name))
            zip.write(bytes)
            zip.closeEntry()
        }
        for (image in session.images) {
            zip.putNextEntry(ZipEntry("word/" + image.target))
            photos.encodeJpeg(image.path, MAX_PHOTO_PX, zip)
            zip.closeEntry()
        }
        zip.finish()
        zip.flush()
    }

    // ----------------------------------------------------------------------------------------------- wypełnianie

    private class PendingImage(val relationId: String, val target: String, val path: String)


    private class Scope(val values: Map<String, String>, val lists: Map<String, List<TemplateItem>>) {
        fun child(item: TemplateItem) = Scope(values + item.values, lists + item.lists)
    }

    private class Session(val data: ReportTemplateData, val photos: PhotoEncoder) {
        val missingKeys = linkedSetOf<String>()
        val images = mutableListOf<PendingImage>()
        private var drawingId = 10_000

        private val filled = Collections.newSetFromMap(IdentityHashMap<Element, Boolean>())


        fun processSegment(parent: Element, nodes: List<Element>, scope: Scope) {
            var i = 0
            while (i < nodes.size) {
                val node = nodes[i]
                val name = if (node.isW("p")) LOOP_START.matchEntire(paragraphText(node).trim())?.groupValues?.get(1) else null
                if (name == null) {
                    processElement(node, scope)
                    i++
                    continue
                }
                val endMarker = "{{/$name}}"
                val end = (i + 1 until nodes.size).firstOrNull { j -> nodes[j].isW("p") && paragraphText(nodes[j]).trim() == endMarker }
                    ?: throw ReportTemplateException("{{#$name}} loop has no closure $endMarker")
                val block = nodes.subList(i + 1, end)
                val anchor = nodes[end]
                for (item in listItems(scope, name)) {
                    val clones = block.map { original ->
                        (original.cloneNode(true) as Element).also { parent.insertBefore(it, anchor) }
                    }
                    processSegment(parent, clones, scope.child(item))
                }
                for (n in nodes.subList(i, end + 1)) parent.removeChild(n)
                i = end + 1
            }
        }

        private fun processElement(node: Element, scope: Scope) {
            if (node.isW("p")) {
                if (node !in filled) fillParagraph(node, scope.values)
                return
            }
            runRowLoops(node, scope)
            fillTree(node, scope.values)
        }

        private fun runRowLoops(root: Element, scope: Scope) {
            for (row in root.descendants("tr")) {
                val firstCell = row.childElements().firstOrNull { it.isW("tc") } ?: continue
                val m = ROW_LOOP.find(firstCell.descendants("p").joinToString("") { paragraphText(it) }) ?: continue
                if (m.range.first != 0) continue
                val name = m.groupValues[1]
                val marker = "{{#$name}}"
                val parent = row.parentNode
                for (item in listItems(scope, name)) {
                    val clone = row.cloneNode(true) as Element
                    for (t in clone.descendants("t")) {
                        if (t.textContent.contains(marker)) t.textContent = t.textContent.replace(marker, "")
                    }
                    fillTree(clone, scope.child(item).values)
                    parent.insertBefore(clone, row)
                }
                parent.removeChild(row)
            }
        }

        fun fillTree(node: Element, scope: Map<String, String>, imagesAllowed: Boolean = true) {
            for (p in node.descendants("p")) {
                if (p !in filled) fillParagraph(p, scope, imagesAllowed)
            }
        }

        private fun listItems(scope: Scope, name: String): List<TemplateItem> =
            scope.lists[name] ?: run {
                missingKeys += "#$name"
                emptyList()
            }

        private fun lookup(scope: Map<String, String>, key: String): String =
            scope[key] ?: run {
                missingKeys += key
                "{{$key}}"
            }

        private fun fillParagraph(p: Element, scope: Map<String, String>, imagesAllowed: Boolean = true) {
            filled += p
            val texts = p.descendants("t")
            val raw = texts.joinToString("") { it.textContent }
            if (!raw.contains("{{")) return

            val total = PLACEHOLDER.findAll(raw).count()
            if (raw.windowed(2).count { it == "{{" } != total) {
                throw ReportTemplateException("Nieprawidłowy znacznik w akapicie: \"${raw.trim().take(120)}\"")
            }

            val whole = PLACEHOLDER.matchEntire(raw.trim())
            if (whole != null && whole.groupValues[1].endsWith(".image")) {
                if (!imagesAllowed) throw ReportTemplateException("Zdjęcie dozwolone tylko w treści dokumentu: ${whole.value}")
                val maxWidthCm = whole.groupValues[2].toIntOrNull() ?: 12
                val maxHeightCm = whole.groupValues[3].toIntOrNull() ?: 9
                fillImageParagraph(p, lookup(scope, whole.groupValues[1]), maxWidthCm, maxHeightCm)
                return
            }

            val inSingleRuns = texts.sumOf { PLACEHOLDER.findAll(it.textContent).count() }
            if (inSingleRuns == total) {
                for (t in texts) {
                    val value = t.textContent
                    if (PLACEHOLDER.containsMatchIn(value)) replaceText(t, PLACEHOLDER.replace(value) { lookup(scope, it.groupValues[1]) })
                }
            } else {
                val runs = p.descendants("r").filter { r -> r.childElements().any { it.isW("t") } }
                val full = PLACEHOLDER.replace(runs.joinToString("") { paragraphText(it) }) { lookup(scope, it.groupValues[1]) }
                setRunText(runs.first(), full)
                for (r in runs.drop(1)) r.parentNode.removeChild(r)
            }
        }

        private fun fillImageParagraph(p: Element, path: String, maxWidthCm: Int, maxHeightCm: Int) {
            for (child in p.childNodes.toList()) {
                if (!(child is Element && child.isW("pPr"))) p.removeChild(child)
            }
            val size = if (path.isBlank()) null else photos.measure(path, MAX_PHOTO_PX)
            if (size == null || size.width <= 0 || size.height <= 0) {
                val doc = p.ownerDocument
                val run = doc.w("r")
                val props = doc.w("rPr")
                props.appendChild(doc.w("i"))
                props.appendChild(doc.w("color").also { it.setAttributeNS(W_NS, "w:val", "6F695D") })
                run.appendChild(props)
                setRunText(run, MISSING_PHOTO_TEXT)
                p.appendChild(run)
                return
            }

            val n = images.size + 1
            val relationId = "rIdReportImg$n"
            images += PendingImage(relationId, "media/report_img$n.jpg", path)

            val cmPerPx = minOf(maxWidthCm.toDouble() / size.width, maxHeightCm.toDouble() / size.height)
            val cx = (size.width * cmPerPx * EMU_PER_CM).toLong()
            val cy = (size.height * cmPerPx * EMU_PER_CM).toLong()
            drawingId++
            p.appendChild(drawingRun(p.ownerDocument, relationId, cx, cy, drawingId, "Zdjęcie $n"))
        }

        fun addImageRelations(entries: MutableMap<String, ByteArray>) {
            if (images.isEmpty()) return
            val relsName = "word/_rels/document.xml.rels"
            val rels = parse(entries[relsName] ?: throw ReportTemplateException("The template does not have $relsName"))
            val existingIds = rels.documentElement.childElements().map { it.getAttribute("Id") }.toSet()
            for (image in images) {
                if (image.relationId in existingIds) throw ReportTemplateException("ID ${image.relationId} jest już zajęty w szablonie")
                val rel = rels.createElementNS(REL_NS, "Relationship")
                rel.setAttribute("Id", image.relationId)
                rel.setAttribute("Type", IMAGE_REL)
                rel.setAttribute("Target", image.target)
                rels.documentElement.appendChild(rel)
            }
            entries[relsName] = serialize(rels)

            val ctName = "[Content_Types].xml"
            val ct = parse(entries[ctName] ?: throw ReportTemplateException("The template does not have $ctName"))
            val hasJpg = ct.documentElement.childElements().any { it.localName == "Default" && it.getAttribute("Extension").equals("jpg", ignoreCase = true) }
            if (!hasJpg) {
                val d = ct.createElementNS(CT_NS, "Default")
                d.setAttribute("Extension", "jpg")
                d.setAttribute("ContentType", "image/jpeg")
                ct.documentElement.insertBefore(d, ct.documentElement.firstChild)
                entries[ctName] = serialize(ct)
            }
        }
    }

    companion object {
        const val MAX_PHOTO_PX = 1600
        const val MISSING_PHOTO_TEXT = "[brak pliku zdjęcia na tym urządzeniu]"
    }
}

// ---------------------------------------------------------------------------------------------------- XML

private const val DOCUMENT = "word/document.xml"
private const val W_NS = "http://schemas.openxmlformats.org/wordprocessingml/2006/main"
private const val R_NS = "http://schemas.openxmlformats.org/officeDocument/2006/relationships"
private const val WP_NS = "http://schemas.openxmlformats.org/drawingml/2006/wordprocessingDrawing"
private const val A_NS = "http://schemas.openxmlformats.org/drawingml/2006/main"
private const val PIC_NS = "http://schemas.openxmlformats.org/drawingml/2006/picture"
private const val XML_NS = "http://www.w3.org/XML/1998/namespace"
private const val REL_NS = "http://schemas.openxmlformats.org/package/2006/relationships"
private const val CT_NS = "http://schemas.openxmlformats.org/package/2006/content-types"
private const val IMAGE_REL = "http://schemas.openxmlformats.org/officeDocument/2006/relationships/image"
private const val EMU_PER_CM = 360_000.0

private val PLACEHOLDER = Regex("""\{\{([\w.]+)(?::(\d+)x(\d+))?\}\}""")
private val LOOP_START = Regex("""\{\{#([\w.]+)\}\}""")
private val ROW_LOOP = Regex("""\{\{#([\w.]+)\}\}""")
private val HEADER_FOOTER = Regex("""word/(header|footer)\d*\.xml""")

private fun readZip(bytes: ByteArray): LinkedHashMap<String, ByteArray> {
    val result = LinkedHashMap<String, ByteArray>()
    ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
        while (true) {
            val entry = zip.nextEntry ?: break
            result[entry.name] = zip.readBytes()
        }
    }
    if (result.isEmpty()) throw ReportTemplateException("The template is not a DOCX file (empty ZIP)")
    return result
}

private fun parse(bytes: ByteArray): Document {
    val factory = DocumentBuilderFactory.newInstance()
    factory.isNamespaceAware = true
    runCatching { factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) }
    return factory.newDocumentBuilder().parse(ByteArrayInputStream(bytes))
}

private fun serialize(doc: Document): ByteArray {
    doc.xmlStandalone = true
    val transformer = TransformerFactory.newInstance().newTransformer()
    transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8")
    transformer.setOutputProperty(OutputKeys.INDENT, "no")
    val out = ByteArrayOutputStream()
    transformer.transform(DOMSource(doc), StreamResult(out))
    return out.toByteArray()
}

private fun Element.isW(localName: String) = namespaceURI == W_NS && this.localName == localName

private fun NodeList.toList(): List<Node> = (0 until length).map { item(it) }

private fun Node.childElements(): List<Element> = childNodes.toList().filterIsInstance<Element>()

private fun Element.descendants(localName: String): List<Element> =
    getElementsByTagNameNS(W_NS, localName).toList().filterIsInstance<Element>()

private fun paragraphText(node: Element): String = node.descendants("t").joinToString("") { it.textContent }

private fun Document.w(localName: String): Element = createElementNS(W_NS, "w:$localName")

private fun Document.textElement(text: String): Element =
    w("t").also {
        it.setAttributeNS(XML_NS, "xml:space", "preserve")
        it.textContent = text
    }

private fun replaceText(t: Element, text: String) {
    val doc = t.ownerDocument
    val parent = t.parentNode
    text.split("\n").forEachIndexed { i, part ->
        if (i > 0) parent.insertBefore(doc.w("br"), t)
        parent.insertBefore(doc.textElement(part), t)
    }
    parent.removeChild(t)
}

private fun setRunText(run: Element, text: String) {
    for (child in run.childElements()) {
        if (child.isW("t") || child.isW("br")) run.removeChild(child)
    }
    val doc = run.ownerDocument
    text.split("\n").forEachIndexed { i, part ->
        if (i > 0) run.appendChild(doc.w("br"))
        run.appendChild(doc.textElement(part))
    }
}

private fun drawingRun(doc: Document, relationId: String, cx: Long, cy: Long, id: Int, name: String): Node {
    val xml = """<w:r xmlns:w="$W_NS" xmlns:r="$R_NS" xmlns:wp="$WP_NS" xmlns:a="$A_NS" xmlns:pic="$PIC_NS">""" +
            """<w:drawing><wp:inline distT="0" distB="0" distL="0" distR="0"><wp:extent cx="$cx" cy="$cy"/>""" +
            """<wp:docPr id="$id" name="$name" descr="$name"/>""" +
            """<wp:cNvGraphicFramePr><a:graphicFrameLocks noChangeAspect="1"/></wp:cNvGraphicFramePr>""" +
            """<a:graphic><a:graphicData uri="$PIC_NS"><pic:pic>""" +
            """<pic:nvPicPr><pic:cNvPr id="0" name="$name"/><pic:cNvPicPr/></pic:nvPicPr>""" +
            """<pic:blipFill><a:blip r:embed="$relationId"/><a:stretch><a:fillRect/></a:stretch></pic:blipFill>""" +
            """<pic:spPr><a:xfrm><a:off x="0" y="0"/><a:ext cx="$cx" cy="$cy"/></a:xfrm><a:prstGeom prst="rect"><a:avLst/></a:prstGeom></pic:spPr>""" +
            """</pic:pic></a:graphicData></a:graphic></wp:inline></w:drawing></w:r>"""
    val snippet = parse(xml.toByteArray(Charsets.UTF_8))
    return doc.importNode(snippet.documentElement, true)
}