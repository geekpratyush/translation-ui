<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="3.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
    <xsl:output method="xml" indent="yes"/>
    <xsl:template match="/">
        <transaction id="{/payment/id}" engine="saxon-he">
            <charge currency="{/payment/currency}"><xsl:value-of select="format-number(/payment/amount, '#,##0.00')"/></charge>
        </transaction>
    </xsl:template>
</xsl:stylesheet>