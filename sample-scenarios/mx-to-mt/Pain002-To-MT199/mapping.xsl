<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns:pain="urn:iso:std:iso:20022:tech:xsd:pain.002.001.15"
    exclude-result-prefixes="pain">
    <xsl:output method="text" encoding="UTF-8"/>
    <xsl:template match="/">
        <xsl:apply-templates select="//pain:CstmrPmtStsRpt"/>
    </xsl:template>
    <xsl:template match="pain:CstmrPmtStsRpt">
        <xsl:text>{1:F01BANKGB2LXXX0000000000}{2:I199CUSTGB2LXXXN}{3:{108:</xsl:text><xsl:value-of select="substring(pain:GrpHdr/pain:MsgId, 1, 16)"/><xsl:text>}}{4:
:20:</xsl:text><xsl:value-of select="substring(pain:GrpHdr/pain:MsgId, 1, 16)"/><xsl:text>
:21:</xsl:text><xsl:value-of select="substring(pain:OrgnlGrpInfAndSts/pain:OrgnlMsgId, 1, 16)"/><xsl:text>
:79:STATUS: </xsl:text><xsl:value-of select="pain:OrgnlGrpInfAndSts/pain:GrpSts"/><xsl:text>
-}</xsl:text>
    </xsl:template>
</xsl:stylesheet>
