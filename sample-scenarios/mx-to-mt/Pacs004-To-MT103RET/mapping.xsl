<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns:pacs="urn:iso:std:iso:20022:tech:xsd:pacs.004.001.15"
    exclude-result-prefixes="pacs">

    <xsl:output method="text" encoding="UTF-8"/>

    <xsl:template match="/">
        <xsl:apply-templates select="//pacs:PmtRtr"/>
    </xsl:template>

    <xsl:template match="pacs:PmtRtr">
        <xsl:text>{1:F01</xsl:text>
        <xsl:value-of select="pacs:GrpHdr/pacs:InstgAgt/pacs:FinInstnId/pacs:BICFI"/>
        <xsl:text>0000000000}{2:I103</xsl:text>
        <xsl:value-of select="pacs:GrpHdr/pacs:InstdAgt/pacs:FinInstnId/pacs:BICFI"/>
        <xsl:text>N}{3:{108:</xsl:text>
        <xsl:value-of select="substring(pacs:GrpHdr/pacs:MsgId, 1, 16)"/>
        <xsl:text>}}{4:
:20:</xsl:text>
        <xsl:value-of select="substring(pacs:TxInf/pacs:RtrId, 1, 16)"/>
        <xsl:text>
:21:</xsl:text>
        <xsl:value-of select="substring(pacs:TxInf/pacs:OrgnlTxId, 1, 16)"/>
        <xsl:text>
:32A:</xsl:text>
        <xsl:value-of select="substring(translate(pacs:TxInf/pacs:OrgnlTxRef/pacs:IntrBkSttlmDt, '-', ''), 3, 6)"/>
        <xsl:value-of select="pacs:TxInf/pacs:RtrdIntrBkSttlmAmt/@Ccy"/>
        <xsl:value-of select="translate(pacs:TxInf/pacs:RtrdIntrBkSttlmAmt, '.', ',')"/>
        <xsl:text>
:70:RETURN REASON: </xsl:text>
        <xsl:value-of select="pacs:TxInf/pacs:RtrRsnInf/pacs:Rsn/pacs:Cd"/>
        <xsl:if test="pacs:TxInf/pacs:RtrRsnInf/pacs:AddtlInf">
            <xsl:text> - </xsl:text>
            <xsl:value-of select="substring(pacs:TxInf/pacs:RtrRsnInf/pacs:AddtlInf, 1, 35)"/>
        </xsl:if>
        <xsl:text>
:71A:SHA
-}</xsl:text>
    </xsl:template>

</xsl:stylesheet>
