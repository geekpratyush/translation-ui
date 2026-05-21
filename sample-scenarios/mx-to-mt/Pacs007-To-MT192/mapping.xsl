<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns:pacs="urn:iso:std:iso:20022:tech:xsd:pacs.007.001.14"
    exclude-result-prefixes="pacs">
    <xsl:output method="text" encoding="UTF-8"/>
    <xsl:template match="/">
        <xsl:apply-templates select="//pacs:FIToFIPmtRvsl"/>
    </xsl:template>
    <xsl:template match="pacs:FIToFIPmtRvsl">
        <xsl:text>{1:F01</xsl:text><xsl:value-of select="pacs:GrpHdr/pacs:InstgAgt/pacs:FinInstnId/pacs:BICFI"/><xsl:text>0000000000}{2:I192</xsl:text><xsl:value-of select="pacs:GrpHdr/pacs:InstdAgt/pacs:FinInstnId/pacs:BICFI"/><xsl:text>N}{3:{108:</xsl:text><xsl:value-of select="substring(pacs:GrpHdr/pacs:MsgId, 1, 16)"/><xsl:text>}}{4:
:20:</xsl:text><xsl:value-of select="substring(pacs:TxInf/pacs:RvslId, 1, 16)"/><xsl:text>
:21:</xsl:text><xsl:value-of select="substring(pacs:TxInf/pacs:OrgnlTxId, 1, 16)"/><xsl:text>
:79:REVERSAL REASON: </xsl:text><xsl:value-of select="pacs:TxInf/pacs:RvslRsnInf/pacs:Rsn/pacs:Cd"/><xsl:text>
-}</xsl:text>
    </xsl:template>
</xsl:stylesheet>
