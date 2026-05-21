<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="2.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns="urn:iso:std:iso:20022:tech:xsd:camt.025.001.09">
    <xsl:output method="xml" indent="yes" encoding="UTF-8"/>
    <xsl:template match="/message">
        <Document>
            <Rct>
                <MsgHdr>
                    <MsgId><xsl:value-of select="block4/field[name='20']/component[@number='1']"/></MsgId>
                </MsgHdr>
                <RctDtls>
                    <OrgnlMsgId>
                        <MsgId><xsl:value-of select="(block4/field[name='21']/component[@number='1'], 'NOTPROVIDED')[1]"/></MsgId>
                    </OrgnlMsgId>
                </RctDtls>
            </Rct>
        </Document>
    </xsl:template>
</xsl:stylesheet>
