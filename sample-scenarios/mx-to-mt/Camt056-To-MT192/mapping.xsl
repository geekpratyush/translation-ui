<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns:camt="urn:iso:std:iso:20022:tech:xsd:camt.056.001.12"
    exclude-result-prefixes="camt">
    <xsl:output method="text" encoding="UTF-8"/>
    <xsl:template match="/">
        <xsl:apply-templates select="//camt:FIToFIPmtCxlReq"/>
    </xsl:template>
    <xsl:template match="camt:FIToFIPmtCxlReq">
        <xsl:text>{1:F01BANKGB2LXXX0000000000}{2:I192BANKFRPPXXXN}{3:{108:</xsl:text><xsl:value-of select="substring(camt:Assgnmt/camt:Id, 1, 16)"/><xsl:text>}}{4:
:20:</xsl:text><xsl:value-of select="substring(camt:Undrlyg/camt:TxInf/camt:CxlId, 1, 16)"/><xsl:text>
:21:</xsl:text><xsl:value-of select="substring(camt:Undrlyg/camt:TxInf/camt:OrgnlTxId, 1, 16)"/><xsl:text>
:79:CANCELLATION REQUEST
-}</xsl:text>
    </xsl:template>
</xsl:stylesheet>
