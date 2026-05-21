<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns:camt="urn:iso:std:iso:20022:tech:xsd:camt.029.001.14"
    exclude-result-prefixes="camt">
    <xsl:output method="text" encoding="UTF-8"/>
    <xsl:template match="/">
        <xsl:apply-templates select="//camt:RsltnOfInvstgtn"/>
    </xsl:template>
    <xsl:template match="camt:RsltnOfInvstgtn">
        <xsl:text>{1:F01BANKGB2LXXX0000000000}{2:I196BANKFRPPXXXN}{3:{108:</xsl:text><xsl:value-of select="substring(camt:Assgnmt/camt:Id, 1, 16)"/><xsl:text>}}{4:
:20:</xsl:text><xsl:value-of select="substring(camt:Assgnmt/camt:Id, 1, 16)"/><xsl:text>
:76:</xsl:text><xsl:value-of select="camt:Sts/camt:Conf"/><xsl:text>
:79:RESOLUTION: </xsl:text><xsl:value-of select="camt:CxlDtls/camt:TxInfAndSts/camt:OrgnlTxId"/><xsl:text>
-}</xsl:text>
    </xsl:template>
</xsl:stylesheet>
