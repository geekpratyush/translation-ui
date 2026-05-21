<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="2.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns="urn:iso:std:iso:20022:tech:xsd:pacs.002.001.16">

    <xsl:output method="xml" indent="yes" encoding="UTF-8"/>

    <xsl:template match="/message">
        <Document>
            <FIToFIPmtStsRpt>
                <GrpHdr>
                    <MsgId><xsl:value-of select="(block3/tag[name='108']/value, block4/field[name='20']/component[@number='1'])[1]"/></MsgId>
                    <CreDtTm><xsl:value-of select="current-dateTime()"/></CreDtTm>
                    <InstgAgt>
                        <FinInstnId>
                            <BICFI><xsl:value-of select="substring(block1/logicalTerminal, 1, 11)"/></BICFI>
                        </FinInstnId>
                    </InstgAgt>
                    <InstdAgt>
                        <FinInstnId>
                            <BICFI><xsl:value-of select="substring(block2/receiverAddress, 1, 11)"/></BICFI>
                        </FinInstnId>
                    </InstdAgt>
                </GrpHdr>
                <TxInfAndSts>
                    <OrgnlTxId><xsl:value-of select="block4/field[name='21']/component[@number='1']"/></OrgnlTxId>
                    <TxSts>ACSC</TxSts>
                    <StsRsnInf>
                        <Rsn>
                            <Cd>G000</Cd>
                        </Rsn>
                        <AddtlInf><xsl:value-of select="block4/field[name='79']/component[@number='1']"/></AddtlInf>
                    </StsRsnInf>
                </TxInfAndSts>
            </FIToFIPmtStsRpt>
        </Document>
    </xsl:template>

</xsl:stylesheet>
