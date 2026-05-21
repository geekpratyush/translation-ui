<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="2.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns:p="urn:iso:std:iso:20022:tech:xsd:pacs.008.001.14"
    exclude-result-prefixes="p">

    <xsl:output method="xml" indent="yes" encoding="UTF-8"/>

    <xsl:template match="/*[local-name()='envelope']">
        
        <xsl:variable name="mergedTree">
            <xsl:apply-templates select="*[local-name()='original']/p:Document" mode="merge">
                <xsl:with-param name="truncNode" select="*[local-name()='truncated']/p:Document"/>
            </xsl:apply-templates>
        </xsl:variable>
        
        <xsl:apply-templates select="$mergedTree" mode="clean"/>
    </xsl:template>

    <xsl:template match="*" mode="merge">
        <xsl:param name="truncNode" as="node()*"/>

        <xsl:element name="{local-name()}" namespace="{namespace-uri()}">
            
            <xsl:for-each select="@*">
                <xsl:variable name="attrName" select="local-name()"/>
                <xsl:attribute name="{local-name()}">
                    <xsl:choose>
                        <xsl:when test="$truncNode/@*[local-name() = $attrName]">
                            <xsl:value-of select="$truncNode/@*[local-name() = $attrName]"/>
                        </xsl:when>
                        <xsl:otherwise>
                            <xsl:value-of select="."/>
                        </xsl:otherwise>
                    </xsl:choose>
                </xsl:attribute>
            </xsl:for-each>

            <xsl:choose>
                <xsl:when test="count(*)=0">
                    <xsl:choose>
                        <xsl:when test="$truncNode/text()">
                            <xsl:value-of select="$truncNode/text()"/>
                        </xsl:when>
                        <xsl:otherwise>
                            <xsl:value-of select="text()"/>
                        </xsl:otherwise>
                    </xsl:choose>
                </xsl:when>
                
                <xsl:otherwise>
                    <xsl:for-each select="*">
                        <xsl:variable name="nodeName" select="local-name()"/>
                        <xsl:variable name="pos" select="count(preceding-sibling::*[local-name() = $nodeName]) + 1"/>
                        <xsl:apply-templates select="." mode="merge">
                            <xsl:with-param name="truncNode" select="$truncNode/*[local-name() = $nodeName][$pos]"/>
                        </xsl:apply-templates>
                    </xsl:for-each>
                </xsl:otherwise>
            </xsl:choose>
        </xsl:element>
    </xsl:template>

    <xsl:template match="@* | node()" mode="clean">
        <xsl:copy>
            <xsl:apply-templates select="@* | node()" mode="clean"/>
        </xsl:copy>
    </xsl:template>

    <xsl:template match="*[not(@*) and normalize-space(string(.)) = '']" mode="clean"/>

    <xsl:template match="p:PstlAdr | p:Adr" mode="clean">
        <xsl:element name="{local-name()}" namespace="{namespace-uri()}">
            <xsl:apply-templates select="p:Nm" mode="clean"/>
            <xsl:apply-templates select="p:Adr" mode="clean"/>
            <xsl:apply-templates select="p:AdrTp" mode="clean"/>
            <xsl:apply-templates select="p:CareOf" mode="clean"/>
            <xsl:apply-templates select="p:Dept" mode="clean"/>
            <xsl:apply-templates select="p:SubDept" mode="clean"/>
            <xsl:apply-templates select="p:StrtNm" mode="clean"/>
            <xsl:apply-templates select="p:BldgNb" mode="clean"/>
            <xsl:apply-templates select="p:BldgNm" mode="clean"/>
            <xsl:apply-templates select="p:Flr" mode="clean"/>
            <xsl:apply-templates select="p:UnitNb" mode="clean"/>
            <xsl:apply-templates select="p:PstBx" mode="clean"/>
            <xsl:apply-templates select="p:Room" mode="clean"/>
            <xsl:apply-templates select="p:PstCd" mode="clean"/>
            <xsl:apply-templates select="p:TwnNm" mode="clean"/>
            <xsl:apply-templates select="p:TwnLctnNm" mode="clean"/>
            <xsl:apply-templates select="p:DstrctNm" mode="clean"/>
            <xsl:apply-templates select="p:CtrySubDvsn" mode="clean"/>
            <xsl:apply-templates select="p:Ctry" mode="clean"/>
            <xsl:apply-templates select="p:AdrLine" mode="clean"/>
        </xsl:element>
    </xsl:template>

    <xsl:template match="p:FinInstnId" mode="clean">
        <xsl:element name="{local-name()}" namespace="{namespace-uri()}">
            <xsl:apply-templates select="p:BICFI | p:BIC" mode="clean"/>
            <xsl:if test="p:ClrSysMmbId[normalize-space() or *]">
                <p:ClrSysMmbId>
                    <xsl:apply-templates select="p:ClrSysMmbId/p:ClrSysId" mode="clean"/>
                    <xsl:apply-templates select="p:ClrSysMmbId/p:MmbId" mode="clean"/>
                </p:ClrSysMmbId>
            </xsl:if>
            <xsl:apply-templates select="p:LEI" mode="clean"/>
            <xsl:apply-templates select="p:Nm" mode="clean"/>
            <xsl:apply-templates select="p:PstlAdr" mode="clean"/>
            <xsl:apply-templates select="p:Othr" mode="clean"/>
        </xsl:element>
    </xsl:template>

    <xsl:template match="p:AdjstmntAmtAndRsn/p:Amt" mode="clean">
        <xsl:element name="{local-name()}" namespace="{namespace-uri()}">
            <xsl:apply-templates select="@*" mode="clean"/>
            <xsl:value-of select="replace(., '-', '')"/>
        </xsl:element>
    </xsl:template>

    <xsl:template match="p:PrefrdMtd/text()[.='EMAIL']" mode="clean">
        <xsl:text>ONLI</xsl:text>
    </xsl:template>

    <xsl:template match="p:RgltryRptg/p:Dtls/p:Inf/text()" mode="clean">
        <xsl:value-of select="substring(., 1, 35)"/>
    </xsl:template>

    <xsl:template match="p:LEI/text()" mode="clean">
        <xsl:value-of select="concat(substring(replace(., '[^A-Z0-9]', '0'), 1, 18), '00')"/>
    </xsl:template>

    <xsl:template match="p:Sgntr/text()" mode="clean">
        <xsl:value-of select="substring(concat(., '00000000000000000000000000000000'), 1, 64)"/>
    </xsl:template>

</xsl:stylesheet>