<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="2.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns="urn:iso:std:iso:20022:tech:xsd:camt.052.001.14">
    <xsl:output method="xml" indent="yes" encoding="UTF-8"/>
    <xsl:template match="/message">
        <Document>
            <BkToCstmrAcctRpt>
                <GrpHdr>
                    <MsgId><xsl:value-of select="block4/field[name='20']/component[@number='1']"/></MsgId>
                    <CreDtTm><xsl:value-of select="current-dateTime()"/></CreDtTm>
                </GrpHdr>
                <Rpt>
                    <Id><xsl:value-of select="block4/field[name='20']/component[@number='1']"/></Id>
                    <Acct><Id><Othr><Id><xsl:value-of select="block4/field[name='25']/component[@number='1']"/></Id></Othr></Id></Acct>
                </Rpt>
            </BkToCstmrAcctRpt>
        </Document>
    </xsl:template>
</xsl:stylesheet>
