<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="2.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns="urn:iso:std:iso:20022:tech:xsd:pacs.008.001.14">

    <xsl:output method="xml" indent="yes" encoding="UTF-8"/>

    <xsl:template match="/message">
        <Document>
            <FIToFICstmrCdtTrf>
                
                <GrpHdr>
                    <MsgId><xsl:value-of select="block3/tag[name='108']/value"/></MsgId>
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

                <CdtTrfTxInf>
                    
                    <PmtId>
                        <InstrId><xsl:value-of select="block4/field[name='20']/component[@number='1']"/></InstrId>
                        <EndToEndId><xsl:value-of select="block4/field[name='20']/component[@number='1']"/></EndToEndId>
                    </PmtId>

                    <xsl:variable name="f32a" select="block4/field[name='32A']"/>
                    <IntrBkSttlmAmt>
                        <xsl:attribute name="Ccy">
                            <xsl:value-of select="$f32a/component[@number='2']"/>
                        </xsl:attribute>
                        <xsl:value-of select="translate($f32a/component[@number='3'], ',', '.')"/>
                    </IntrBkSttlmAmt>

                    <IntrBkSttlmDt>
                        <xsl:variable name="dateStr" select="$f32a/component[@number='1']"/>
                        <xsl:value-of select="concat('20', substring($dateStr, 1, 2), '-', substring($dateStr, 3, 2), '-', substring($dateStr, 5, 2))"/>
                    </IntrBkSttlmDt>

                    <xsl:if test="block4/field[name='33B']">
                        <xsl:variable name="f33b" select="block4/field[name='33B']"/>
                        <InstdAmt>
                            <xsl:attribute name="Ccy">
                                <xsl:value-of select="$f33b/component[@number='1']"/>
                            </xsl:attribute>
                            <xsl:value-of select="translate($f33b/component[@number='2'], ',', '.')"/>
                        </InstdAmt>
                    </xsl:if>

                    <xsl:if test="block4/field[name='36']">
                        <XchgRate><xsl:value-of select="translate(block4/field[name='36']/component[@number='1'], ',', '.')"/></XchgRate>
                    </xsl:if>

                    <ChrgBr>
                        <xsl:choose>
                            <xsl:when test="block4/field[name='71A']/component[@number='1'] = 'OUR'">DEBT</xsl:when>
                            <xsl:when test="block4/field[name='71A']/component[@number='1'] = 'BEN'">CRED</xsl:when>
                            <xsl:otherwise>SHAR</xsl:otherwise>
                        </xsl:choose>
                    </ChrgBr>

                    <xsl:for-each select="block4/field[name='71F']">
                        <ChrgsInf>
                            <Amt>
                                <xsl:attribute name="Ccy">
                                    <xsl:value-of select="component[@number='1']"/>
                                </xsl:attribute>
                                <xsl:value-of select="translate(component[@number='2'], ',', '.')"/>
                            </Amt>
                            <Agt>
                                <FinInstnId>
                                    <BICFI><xsl:value-of select="substring(../../block1/logicalTerminal, 1, 11)"/></BICFI>
                                </FinInstnId>
                            </Agt>
                        </ChrgsInf>
                    </xsl:for-each>

                    <xsl:if test="block4/field[name='51A']">
                        <PrvsInstgAgt1>
                            <FinInstnId>
                                <BICFI><xsl:value-of select="block4/field[name='51A']/component[@number='3']"/></BICFI>
                            </FinInstnId>
                        </PrvsInstgAgt1>
                    </xsl:if>

                    <xsl:if test="block4/field[name='56A']">
                        <IntrmyAgt1>
                            <FinInstnId>
                                <BICFI><xsl:value-of select="block4/field[name='56A']/component[@number='3']"/></BICFI>
                            </FinInstnId>
                        </IntrmyAgt1>
                    </xsl:if>

                    <xsl:variable name="f50k" select="block4/field[name='50K']"/>
                    <Dbtr>
                        <Nm><xsl:value-of select="$f50k/component[@number='2']"/></Nm>
                        <PstlAdr>
                            <AdrLine><xsl:value-of select="$f50k/component[@number='3']"/></AdrLine>
                            <xsl:if test="$f50k/component[@number='4']">
                                <AdrLine><xsl:value-of select="$f50k/component[@number='4']"/></AdrLine>
                            </xsl:if>
                        </PstlAdr>
                    </Dbtr>

                    <xsl:if test="$f50k/component[@number='1']">
                        <DbtrAcct>
                            <Id>
                                <xsl:choose>
                                    <xsl:when test="matches($f50k/component[@number='1'], '^[A-Z]{2}[0-9]{2}')">
                                        <IBAN><xsl:value-of select="$f50k/component[@number='1']"/></IBAN>
                                    </xsl:when>
                                    <xsl:otherwise>
                                        <Othr>
                                            <Id><xsl:value-of select="$f50k/component[@number='1']"/></Id>
                                        </Othr>
                                    </xsl:otherwise>
                                </xsl:choose>
                            </Id>
                        </DbtrAcct>
                    </xsl:if>

                    <xsl:if test="block4/field[name='52A']">
                        <DbtrAgt>
                            <FinInstnId>
                                <BICFI><xsl:value-of select="block4/field[name='52A']/component[@number='3']"/></BICFI>
                            </FinInstnId>
                        </DbtrAgt>
                    </xsl:if>

                    <xsl:if test="block4/field[name='57A']">
                        <CdtrAgt>
                            <FinInstnId>
                                <BICFI><xsl:value-of select="block4/field[name='57A']/component[@number='3']"/></BICFI>
                            </FinInstnId>
                        </CdtrAgt>
                    </xsl:if>

                    <xsl:variable name="f59" select="block4/field[name='59']"/>
                    <Cdtr>
                        <Nm><xsl:value-of select="$f59/component[@number='2']"/></Nm>
                        <PstlAdr>
                            <AdrLine><xsl:value-of select="$f59/component[@number='3']"/></AdrLine>
                            <xsl:if test="$f59/component[@number='4']">
                                <AdrLine><xsl:value-of select="$f59/component[@number='4']"/></AdrLine>
                            </xsl:if>
                        </PstlAdr>
                    </Cdtr>

                    <xsl:if test="$f59/component[@number='1']">
                        <CdtrAcct>
                            <Id>
                                <xsl:choose>
                                    <xsl:when test="matches($f59/component[@number='1'], '^[A-Z]{2}[0-9]{2}')">
                                        <IBAN><xsl:value-of select="$f59/component[@number='1']"/></IBAN>
                                    </xsl:when>
                                    <xsl:otherwise>
                                        <Othr>
                                            <Id><xsl:value-of select="$f59/component[@number='1']"/></Id>
                                        </Othr>
                                    </xsl:otherwise>
                                </xsl:choose>
                            </Id>
                        </CdtrAcct>
                    </xsl:if>

                    <xsl:if test="block4/field[name='23E']">
                        <InstrForCdtrAgt>
                            <Cd><xsl:value-of select="block4/field[name='23E']/component[@number='1']"/></Cd>
                            <xsl:if test="block4/field[name='23E']/component[@number='2']">
                                <InstrInf><xsl:value-of select="block4/field[name='23E']/component[@number='2']"/></InstrInf>
                            </xsl:if>
                        </InstrForCdtrAgt>
                    </xsl:if>

                    <xsl:if test="block4/field[name='70']">
                        <RmtInf>
                            <Ustrd><xsl:value-of select="block4/field[name='70']/component[@number='1']"/></Ustrd>
                        </RmtInf>
                    </xsl:if>

                </CdtTrfTxInf>
            </FIToFICstmrCdtTrf>
        </Document>
    </xsl:template>

</xsl:stylesheet>