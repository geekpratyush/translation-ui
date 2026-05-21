<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns:pacs="urn:iso:std:iso:20022:tech:xsd:pacs.009.001.13"
    exclude-result-prefixes="pacs">
    <xsl:output method="text" encoding="UTF-8"/>
    <xsl:template match="/">
        <xsl:apply-templates select="//pacs:FICdtTrf"/>
    </xsl:template>
    <xsl:template match="pacs:FICdtTrf">
        <xsl:text>{1:F01BANKGB2LXXX0000000000}{2:I202BANKFRPPXXXNADV}{3:{108:</xsl:text><xsl:value-of select="substring(pacs:GrpHdr/pacs:MsgId, 1, 16)"/><xsl:text>}}{4:
:20:</xsl:text><xsl:value-of select="substring(pacs:CdtTrfTxInf/pacs:PmtId/pacs:TxId, 1, 16)"/><xsl:text>
:21:</xsl:text><xsl:value-of select="substring(pacs:CdtTrfTxInf/pacs:PmtId/pacs:InstrId, 1, 16)"/><xsl:text>
-}</xsl:text>
    </xsl:template>
</xsl:stylesheet>
