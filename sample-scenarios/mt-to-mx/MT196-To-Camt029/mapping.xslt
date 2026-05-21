<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="2.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns="urn:iso:std:iso:20022:tech:xsd:camt.029.001.14">
    <xsl:output method="xml" indent="yes" encoding="UTF-8"/>
    <xsl:template match="/message">
        <Document>
            <RsltnOfInvstgtn>
                <Assgnmt>
                    <Id><xsl:value-of select="block4/field[name='20']/component[@number='1']"/></Id>
                    <Assgnr><Pty><Nm>ASSIGNOR</Nm></Pty></Assgnr>
                    <Assgne><Pty><Nm>ASSIGNEE</Nm></Pty></Assgne>
                    <CreDtTm><xsl:value-of select="current-dateTime()"/></CreDtTm>
                </Assgnmt>
                <Sts><Conf><xsl:value-of select="(block4/field[name='76']/component[@number='1'], 'ACCP')[1]"/></Conf></Sts>
                <CxlDtls>
                    <TxInfAndSts>
                        <OrgnlTxId><xsl:value-of select="block4/field[name='21']/component[@number='1']"/></OrgnlTxId>
                    </TxInfAndSts>
                </CxlDtls>
            </RsltnOfInvstgtn>
        </Document>
    </xsl:template>
</xsl:stylesheet>
