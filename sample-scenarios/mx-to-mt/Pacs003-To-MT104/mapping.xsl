<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns:pacs="urn:iso:std:iso:20022:tech:xsd:pacs.003.001.12"
    exclude-result-prefixes="pacs">
    <xsl:output method="text" encoding="UTF-8"/>
    <xsl:template match="/">
        <xsl:apply-templates select="//pacs:FIToFICstmrDrctDbt"/>
    </xsl:template>
    <xsl:template match="pacs:FIToFICstmrDrctDbt">
        <xsl:text>{1:F01</xsl:text><xsl:value-of select="pacs:GrpHdr/pacs:InstgAgt/pacs:FinInstnId/pacs:BICFI"/><xsl:text>0000000000}{2:I104</xsl:text><xsl:value-of select="pacs:GrpHdr/pacs:InstdAgt/pacs:FinInstnId/pacs:BICFI"/><xsl:text>N}{3:{108:</xsl:text><xsl:value-of select="substring(pacs:GrpHdr/pacs:MsgId, 1, 16)"/><xsl:text>}}{4:
:20:</xsl:text><xsl:value-of select="substring(pacs:DrctDbtTxInf/pacs:PmtId/pacs:TxId, 1, 16)"/><xsl:text>
:21:</xsl:text><xsl:value-of select="substring(pacs:DrctDbtTxInf/pacs:PmtId/pacs:EndToEndId, 1, 16)"/><xsl:text>
:32A:</xsl:text><xsl:value-of select="substring(translate(pacs:DrctDbtTxInf/pacs:InstdDt, '-', ''), 3, 6)"/><xsl:value-of select="pacs:DrctDbtTxInf/pacs:IntrBkSttlmAmt/@Ccy"/><xsl:value-of select="translate(pacs:DrctDbtTxInf/pacs:IntrBkSttlmAmt, '.', ',')"/><xsl:text>
-}</xsl:text>
    </xsl:template>
</xsl:stylesheet>
