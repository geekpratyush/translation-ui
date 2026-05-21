<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="2.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns="urn:iso:std:iso:20022:tech:xsd:camt.050.001.07">
    <xsl:output method="xml" indent="yes" encoding="UTF-8"/>
    <xsl:template match="/message">
        <Document>
            <LqdtyCdtTrf>
                <MsgHdr>
                    <MsgId><xsl:value-of select="block4/field[name='20']/component[@number='1']"/></MsgId>
                </MsgHdr>
                <LqdtyCdtTrf>
                    <LqdtyTrfId>
                        <InstrId><xsl:value-of select="block4/field[name='20']/component[@number='1']"/></InstrId>
                        <EndToEndId><xsl:value-of select="(block4/field[name='21']/component[@number='1'], 'NOTPROVIDED')[1]"/></EndToEndId>
                    </LqdtyTrfId>
                    <TrfdAmt>
                        <AmtWthtCcy><xsl:value-of select="translate(block4/field[name='32A']/component[@number='3'], ',', '.')"/></AmtWthtCcy>
                    </TrfdAmt>
                </LqdtyCdtTrf>
            </LqdtyCdtTrf>
        </Document>
    </xsl:template>
</xsl:stylesheet>
