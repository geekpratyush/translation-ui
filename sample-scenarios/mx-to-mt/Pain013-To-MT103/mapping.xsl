<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns:pain="urn:iso:std:iso:20022:tech:xsd:pain.013.001.12"
    exclude-result-prefixes="pain">
    <xsl:output method="text" encoding="UTF-8"/>
    <xsl:template match="/">
        <xsl:apply-templates select="//pain:CdtrPmtActvtnReq"/>
    </xsl:template>
    <xsl:template match="pain:CdtrPmtActvtnReq">
        <xsl:text>{1:F01BANKFRPPXXX0000000000}{2:I103BANKGB2LXXXN}{3:{108:</xsl:text><xsl:value-of select="substring(pain:GrpHdr/pain:MsgId, 1, 16)"/><xsl:text>}}{4:
:20:</xsl:text><xsl:value-of select="substring(pain:PmtInf/pain:CdtTrfTx/pain:PmtId/InstrId, 1, 16)"/><xsl:text>
:32A:</xsl:text><xsl:value-of select="substring(translate(pain:GrpHdr/pain:CreDtTm, ':-.T', ''), 3, 6)"/><xsl:value-of select="pain:PmtInf/pain:CdtTrfTx/pain:Amt/pain:InstdAmt/@Ccy"/><xsl:value-of select="translate(pain:PmtInf/pain:CdtTrfTx/pain:Amt/pain:InstdAmt, '.', ',')"/><xsl:text>
:59:</xsl:text><xsl:value-of select="substring(pain:PmtInf/pain:CdtTrfTx/pain:Cdtr/pain:Nm, 1, 35)"/><xsl:text>
-}</xsl:text>
    </xsl:template>
</xsl:stylesheet>
