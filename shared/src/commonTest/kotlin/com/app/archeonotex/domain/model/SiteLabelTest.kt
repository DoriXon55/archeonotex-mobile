package com.app.archeonotex.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SiteLabelTest {

    @Test
    fun localityNameAndNumber() = assertEquals("Tczew – Stare Miasto 14", siteLabel("Tczew", "Stare Miasto", "14"))

    @Test
    fun localityAndNumberOnly() = assertEquals("Tczew 34", siteLabel("Tczew", null, "34"))

    @Test
    fun newSiteWithoutNumbers() = assertEquals("Tczew", siteLabel(" Tczew ", " ", null))

    @Test
    fun azpWithAreaAndNumber() = assertEquals("AZP 17-45/80", azpLabel("17-45", "80"))

    @Test
    fun azpWithAreaOnly() = assertEquals("AZP 17-45", azpLabel("17-45", null))

    @Test
    fun noAzpWithoutArea() = assertNull(azpLabel(null, "80"))
}