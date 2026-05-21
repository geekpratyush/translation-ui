<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="2.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns="urn:iso:std:iso:20022:tech:xsd:pacs.009.001.13">

    <xsl:output method="xml" indent="yes" encoding="UTF-8"/>

    <xsl:template match="/message">
        <Document>
            <FICdtTrf>
                <GrpHdr>
                    <MsgId><xsl:value-of select="(block3/tag[name='108']/value, block4/field[name='20']/component[@number='1'])[1]"/></MsgId>
                    <CreDtTm><xsl:value-of select="current-dateTime()"/></CreDtTm>
                    <NbOfTxs>1</NbOfTxs>
                    <SttlmInf><SttlmMtd>COVE</SttlmMtd></SttlmInf>
                    <InstgAgt><FinInstnId><BICFI><xsl:value-of select="substring(block1/logicalTerminal, 1, 11)"/></BICFI></FinInstnId></InstgAgt>
                    <InstdAgt><FinInstnId><BICFI><xsl:value-of select="substring(block2/receiverAddress, 1, 11)"/></BICFI></FinInstnId></InstdAgt>
                </GrpHdr>
                <CdtTrfTxInf>
                    <PmtId>
                        <xsl:if test="block4/field[name='20']">
                            <InstrId><xsl:value-of select="block4/field[name='20']/component[@number='1']"/></InstrId>
                        </xsl:if>
                        <EndToEndId><xsl:value-of select="(block4/field[name='21']/component[@number='1'], 'NOTPROVIDED')[1]"/></EndToEndId>
                        <TxId><xsl:value-of select="block4/field[name='20']/component[@number='1']"/></TxId>
                    </PmtId>
                    <xsl:variable name="f32a" select="block4/field[name='32A']"/>
                    <IntrBkSttlmAmt>
                        <xsl:attribute name="Ccy"><xsl:value-of select="$f32a/component[@number='2']"/></xsl:attribute>
                        <xsl:value-of select="translate($f32a/component[@number='3'], ',', '.')"/>
                    </IntrBkSttlmAmt>
                    <IntrBkSttlmDt>
                        <xsl:variable name="dateStr" select="$f32a/component[@number='1']"/>
                        <xsl:value-of select="concat('20', substring($dateStr, 1, 2), '-', substring($dateStr, 3, 2), '-', substring($dateStr, 5, 2))"/>
                    </IntrBkSttlmDt>
                    <InstgAgt><FinInstnId><BICFI><xsl:value-of select="substring(block1/logicalTerminal, 1, 11)"/></BICFI></FinInstnId></InstgAgt>
                    <InstdAgt><FinInstnId><BICFI><xsl:value-of select="substring(block2/receiverAddress, 1, 11)"/></BICFI></FinInstnId></InstdAgt>
                    <Dbtr><FinInstnId><BICFI><xsl:value-of select="(block4/field[name='52A']/component[@number='3'], 'BANKUS33XXX')[1]"/></BICFI></FinInstnId></Dbtr>
                    <Cdtr><FinInstnId><BICFI><xsl:value-of select="(block4/field[name='58A']/component[@number='3'], 'BANKUS33XXX')[1]"/></BICFI></FinInstnId></Cdtr>
                </CdtTrfTxInf>
            </FICdtTrf>
        </Document>
    </xsl:template>

</xsl:stylesheet>
