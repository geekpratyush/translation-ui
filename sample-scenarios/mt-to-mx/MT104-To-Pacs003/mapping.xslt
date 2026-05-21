<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="2.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns="urn:iso:std:iso:20022:tech:xsd:pacs.003.001.12">
    <xsl:output method="xml" indent="yes" encoding="UTF-8"/>
    <xsl:template match="/message">
        <Document>
            <FIToFICstmrDrctDbt>
                <GrpHdr>
                    <MsgId><xsl:value-of select="(block3/tag[name='108']/value, block4/field[name='20']/component[@number='1'])[1]"/></MsgId>
                    <CreDtTm><xsl:value-of select="current-dateTime()"/></CreDtTm>
                    <NbOfTxs>1</NbOfTxs>
                    <SttlmInf>
                        <SttlmMtd>INDA</SttlmMtd>
                    </SttlmInf>
                    <InstgAgt><FinInstnId><BICFI><xsl:value-of select="substring(block1/logicalTerminal, 1, 11)"/></BICFI></FinInstnId></InstgAgt>
                    <InstdAgt><FinInstnId><BICFI><xsl:value-of select="substring(block2/receiverAddress, 1, 11)"/></BICFI></FinInstnId></InstdAgt>
                </GrpHdr>
                <DrctDbtTxInf>
                    <PmtId>
                        <InstrId><xsl:value-of select="block4/field[name='20']/component[@number='1']"/></InstrId>
                        <EndToEndId><xsl:value-of select="(block4/field[name='21']/component[@number='1'], 'NOTPROVIDED')[1]"/></EndToEndId>
                        <TxId><xsl:value-of select="block4/field[name='20']/component[@number='1']"/></TxId>
                    </PmtId>
                    <xsl:variable name="f32a" select="block4/field[name='32A']"/>
                    <IntrBkSttlmAmt>
                        <xsl:attribute name="Ccy"><xsl:value-of select="$f32a/component[@number='2']"/></xsl:attribute>
                        <xsl:value-of select="translate($f32a/component[@number='3'], ',', '.')"/>
                    </IntrBkSttlmAmt>
                    <ChrgBr>SHAR</ChrgBr>
                    <Cdtr>
                        <Nm><xsl:value-of select="(block4/field[name='59']/component[@number='2'], 'Unknown Creditor')[1]"/></Nm>
                    </Cdtr>
                    <CdtrAgt>
                        <FinInstnId>
                            <BICFI><xsl:value-of select="(block4/field[name='57A']/component[@number='3'], 'BANKUS33XXX')[1]"/></BICFI>
                        </FinInstnId>
                    </CdtrAgt>
                    <Dbtr>
                        <Nm><xsl:value-of select="(block4/field[name='50K']/component[@number='2'], 'Unknown Debtor')[1]"/></Nm>
                    </Dbtr>
                    <DbtrAcct>
                        <Id>
                            <Othr>
                                <Id><xsl:value-of select="(block4/field[name='50K']/component[@number='1'], 'NOTPROVIDED')[1]"/></Id>
                            </Othr>
                        </Id>
                    </DbtrAcct>
                    <DbtrAgt>
                        <FinInstnId>
                            <BICFI><xsl:value-of select="(block4/field[name='52A']/component[@number='3'], 'BANKUS33XXX')[1]"/></BICFI>
                        </FinInstnId>
                    </DbtrAgt>
                </DrctDbtTxInf>
            </FIToFICstmrDrctDbt>
        </Document>
    </xsl:template>
</xsl:stylesheet>
