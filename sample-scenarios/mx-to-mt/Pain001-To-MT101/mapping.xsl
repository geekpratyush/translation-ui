<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns:pain="urn:iso:std:iso:20022:tech:xsd:pain.001.001.13"
    exclude-result-prefixes="pain">
    <xsl:output method="text" encoding="UTF-8"/>
    <xsl:template match="/">
        <xsl:apply-templates select="//pain:CstmrCdtTrfInitn"/>
    </xsl:template>
    <xsl:template match="pain:CstmrCdtTrfInitn">
        <xsl:text>{1:F01</xsl:text><xsl:value-of select="pain:GrpHdr/pain:InitgPty/pain:Id/pain:OrgId/pain:AnyBIC"/><xsl:text>0000000000}{2:I101BANKGB2LXXXN}{3:{108:</xsl:text><xsl:value-of select="substring(pain:GrpHdr/pain:MsgId, 1, 16)"/><xsl:text>}}{4:
:20:</xsl:text><xsl:value-of select="substring(pain:PmtInf/pain:CdtTrfTxInf/pain:PmtId/pain:InstrId, 1, 16)"/><xsl:text>
:30:</xsl:text><xsl:value-of select="substring(translate(pain:PmtInf/pain:ReqdExctnDt/pain:Dt, '-', ''), 3, 6)"/><xsl:text>
:32B:</xsl:text><xsl:value-of select="pain:PmtInf/pain:CdtTrfTxInf/pain:Amt/pain:InstdAmt/@Ccy"/><xsl:value-of select="translate(pain:PmtInf/pain:CdtTrfTxInf/pain:Amt/pain:InstdAmt, '.', ',')"/><xsl:text>
:50L:</xsl:text><xsl:value-of select="substring(pain:PmtInf/pain:Dbtr/pain:Nm, 1, 35)"/><xsl:text>
:59:</xsl:text><xsl:value-of select="substring(pain:PmtInf/pain:CdtTrfTxInf/pain:Cdtr/pain:Nm, 1, 35)"/><xsl:text>
:70:</xsl:text><xsl:value-of select="substring(pain:PmtInf/pain:CdtTrfTxInf/pain:RmtInf/pain:Ustrd, 1, 35)"/><xsl:text>
-}</xsl:text>
    </xsl:template>
</xsl:stylesheet>
