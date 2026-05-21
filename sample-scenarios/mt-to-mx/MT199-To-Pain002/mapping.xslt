<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="2.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns="urn:iso:std:iso:20022:tech:xsd:pain.002.001.15">
    <xsl:output method="xml" indent="yes" encoding="UTF-8"/>
    <xsl:template match="/message">
        <Document>
            <CstmrPmtStsRpt>
                <GrpHdr>
                    <MsgId><xsl:value-of select="block4/field[name='20']/component[@number='1']"/></MsgId>
                    <CreDtTm><xsl:value-of select="current-dateTime()"/></CreDtTm>
                    <InitgPty><Nm>REPORTING BANK</Nm></InitgPty>
                </GrpHdr>
                <OrgnlGrpInfAndSts>
                    <OrgnlMsgId><xsl:value-of select="block4/field[name='21']/component[@number='1']"/></OrgnlMsgId>
                    <OrgnlMsgNmId>pain.001.001.13</OrgnlMsgNmId>
                    <GrpSts>ACTC</GrpSts>
                </OrgnlGrpInfAndSts>
            </CstmrPmtStsRpt>
        </Document>
    </xsl:template>
</xsl:stylesheet>
