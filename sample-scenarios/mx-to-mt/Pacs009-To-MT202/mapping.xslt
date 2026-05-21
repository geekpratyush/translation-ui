<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="2.0"
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
                xmlns:pacs="urn:iso:std:iso:20022:tech:xsd:pacs.009.001.08"
                exclude-result-prefixes="pacs">
    <xsl:output method="text" encoding="UTF-8"/>
    <xsl:template match="/">
        <xsl:text>{1:F01}</xsl:text>
        <xsl:value-of select="/pacs:Document/pacs:FICdtTrf/pacs:CdtTrfTxInf/pacs:Dbtr/pacs:FinInstnId/pacs:BICFI"/>
        <xsl:text>AXXX0000000000}</xsl:text>
        <xsl:text>&#10;{2:I202}</xsl:text>
        <xsl:value-of select="/pacs:Document/pacs:FICdtTrf/pacs:CdtTrfTxInf/pacs:Cdtr/pacs:FinInstnId/pacs:BICFI"/>
        <xsl:text>N}</xsl:text>
        <xsl:text>&#10;{4:&#10;</xsl:text>
        <xsl:text>:20:</xsl:text><xsl:value-of select="substring(/pacs:Document/pacs:FICdtTrf/pacs:CdtTrfTxInf/pacs:PmtId/pacs:EndToEndId, 1, 16)"/><xsl:text>&#10;</xsl:text>
        <xsl:text>:21:NONREF&#10;</xsl:text>
        <xsl:text>:32A:260521USD</xsl:text>
        <xsl:value-of select="translate(format-number(/pacs:Document/pacs:FICdtTrf/pacs:CdtTrfTxInf/pacs:IntrBkSttlmAmt, '0.00'), '.', ',')"/><xsl:text>&#10;</xsl:text>
        <xsl:text>:52A:/</xsl:text><xsl:value-of select="/pacs:Document/pacs:FICdtTrf/pacs:CdtTrfTxInf/pacs:Dbtr/pacs:FinInstnId/pacs:BICFI"/><xsl:text>&#10;</xsl:text>
        <xsl:text>:58A:/</xsl:text><xsl:value-of select="/pacs:Document/pacs:FICdtTrf/pacs:CdtTrfTxInf/pacs:Cdtr/pacs:FinInstnId/pacs:BICFI"/><xsl:text>&#10;</xsl:text>
        <xsl:text>-}</xsl:text>
    </xsl:template>
</xsl:stylesheet>