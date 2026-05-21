<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns:camt="urn:iso:std:iso:20022:tech:xsd:camt.052.001.14"
    exclude-result-prefixes="camt">
    <xsl:output method="text" encoding="UTF-8"/>
    <xsl:template match="/">
        <xsl:apply-templates select="//camt:BkToCstmrAcctRpt"/>
    </xsl:template>
    <xsl:template match="camt:BkToCstmrAcctRpt">
        <xsl:text>{1:F01BANKGB2LXXX0000000000}{2:I942CUSTGB2LXXXN}{3:{108:</xsl:text><xsl:value-of select="substring(camt:GrpHdr/camt:MsgId, 1, 16)"/><xsl:text>}}{4:
:20:</xsl:text><xsl:value-of select="substring(camt:Rpt/camt:Id, 1, 16)"/><xsl:text>
:25:</xsl:text><xsl:value-of select="camt:Rpt/camt:Acct/camt:Id/camt:IBAN"/><xsl:text>
-}</xsl:text>
    </xsl:template>
</xsl:stylesheet>
