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
        <xsl:text>{1:F01</xsl:text>
        <xsl:value-of select="pacs:GrpHdr/pacs:InstgAgt/pacs:FinInstnId/pacs:BICFI"/>
        <xsl:text>0000000000}{2:I202</xsl:text>
        <xsl:value-of select="pacs:GrpHdr/pacs:InstdAgt/pacs:FinInstnId/pacs:BICFI"/>
        <xsl:text>N}{3:{108:</xsl:text>
        <xsl:value-of select="substring(pacs:GrpHdr/pacs:MsgId, 1, 16)"/>
        <xsl:text>}}{4:
:20:</xsl:text>
        <xsl:value-of select="substring(pacs:CdtTrfTxInf/pacs:PmtId/pacs:TxId, 1, 16)"/>
        <xsl:text>
:21:</xsl:text>
        <xsl:value-of select="substring(pacs:CdtTrfTxInf/pacs:PmtId/pacs:InstrId, 1, 16)"/>
        <xsl:text>
:32A:</xsl:text>
        <xsl:value-of select="substring(translate(pacs:CdtTrfTxInf/pacs:IntrBkSttlmDt, '-', ''), 3, 6)"/>
        <xsl:value-of select="pacs:CdtTrfTxInf/pacs:IntrBkSttlmAmt/@Ccy"/>
        <xsl:value-of select="translate(pacs:CdtTrfTxInf/pacs:IntrBkSttlmAmt, '.', ',')"/>
        <xsl:text>
:52A:</xsl:text>
        <xsl:value-of select="pacs:CdtTrfTxInf/pacs:Dbtr/pacs:FinInstnId/pacs:BICFI"/>
        <xsl:text>
:58A:</xsl:text>
        <xsl:value-of select="pacs:CdtTrfTxInf/pacs:Cdtr/pacs:FinInstnId/pacs:BICFI"/>
        <xsl:text>
-}</xsl:text>
    </xsl:template>

</xsl:stylesheet>
