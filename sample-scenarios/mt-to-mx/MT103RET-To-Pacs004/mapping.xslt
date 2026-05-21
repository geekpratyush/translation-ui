<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="2.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns="urn:iso:std:iso:20022:tech:xsd:pacs.004.001.15">

    <xsl:output method="xml" indent="yes" encoding="UTF-8"/>

    <xsl:template match="/message">
        <Document>
            <PmtRtr>
                <GrpHdr>
                    <MsgId><xsl:value-of select="(block3/tag[name='108']/value, block4/field[name='20']/component[@number='1'])[1]"/></MsgId>
                    <CreDtTm><xsl:value-of select="current-dateTime()"/></CreDtTm>
                    <NbOfTxs>1</NbOfTxs>
                    <SttlmInf>
                        <SttlmMtd>INDA</SttlmMtd>
                    </SttlmInf>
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
                <TxInf>
                    <RtrId><xsl:value-of select="block4/field[name='20']/component[@number='1']"/></RtrId>
                    <OrgnlTxId><xsl:value-of select="block4/field[name='21']/component[@number='1']"/></OrgnlTxId>
                    <xsl:variable name="f32a" select="block4/field[name='32A']"/>
                    <RtrdIntrBkSttlmAmt>
                        <xsl:attribute name="Ccy">
                            <xsl:value-of select="$f32a/component[@number='2']"/>
                        </xsl:attribute>
                        <xsl:value-of select="translate($f32a/component[@number='3'], ',', '.')"/>
                    </RtrdIntrBkSttlmAmt>
                    <RtrRsnInf>
                        <Rsn>
                            <Cd>AC04</Cd>
                        </Rsn>
                        <AddtlInf><xsl:value-of select="block4/field[name='70']/component[@number='1']"/></AddtlInf>
                    </RtrRsnInf>
                    <OrgnlTxRef>
                        <IntrBkSttlmDt>
                            <xsl:variable name="dateStr" select="$f32a/component[@number='1']"/>
                            <xsl:value-of select="concat('20', substring($dateStr, 1, 2), '-', substring($dateStr, 3, 2), '-', substring($dateStr, 5, 2))"/>
                        </IntrBkSttlmDt>
                    </OrgnlTxRef>
                </TxInf>
            </PmtRtr>
        </Document>
    </xsl:template>

</xsl:stylesheet>
