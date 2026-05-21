<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="2.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns="urn:iso:std:iso:20022:tech:xsd:camt.054.001.14">
    <xsl:output method="xml" indent="yes" encoding="UTF-8"/>
    <xsl:template match="/message">
        <Document>
            <BkToCstmrDbtCdtNtfctn>
                <GrpHdr>
                    <MsgId><xsl:value-of select="block4/field[name='20']/component[@number='1']"/></MsgId>
                    <CreDtTm><xsl:value-of select="current-dateTime()"/></CreDtTm>
                </GrpHdr>
                <Ntfctn>
                    <Id><xsl:value-of select="block4/field[name='20']/component[@number='1']"/></Id>
                    <Acct><Id><Othr><Id><xsl:value-of select="block4/field[name='25']/component[@number='1']"/></Id></Othr></Id></Acct>
                    <Ntry>
                        <Amt>
                            <xsl:attribute name="Ccy"><xsl:value-of select="block4/field[name='32A']/component[@number='2']"/></xsl:attribute>
                            <xsl:value-of select="translate(block4/field[name='32A']/component[@number='3'], ',', '.')"/>
                        </Amt>
                        <CdtDbtInd>CRDT</CdtDbtInd>
                        <Sts><Cd>BOOK</Cd></Sts>
                        <BkTxCd>
                            <Domn>
                                <Cd>PMNT</Cd>
                                <Fmly>
                                    <Cd>ICDT</Cd>
                                    <SubFmlyCd>OTHR</SubFmlyCd>
                                </Fmly>
                            </Domn>
                        </BkTxCd>
                        <NtryDtls>
                            <TxDtls>
                                <Refs>
                                    <EndToEndId><xsl:value-of select="block4/field[name='21']/component[@number='1']"/></EndToEndId>
                                </Refs>
                            </TxDtls>
                        </NtryDtls>
                    </Ntry>
                </Ntfctn>
            </BkToCstmrDbtCdtNtfctn>
        </Document>
    </xsl:template>
</xsl:stylesheet>
