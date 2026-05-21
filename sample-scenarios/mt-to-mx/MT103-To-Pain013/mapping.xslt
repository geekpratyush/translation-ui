<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="2.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns="urn:iso:std:iso:20022:tech:xsd:pain.013.001.12">
    <xsl:output method="xml" indent="yes" encoding="UTF-8"/>
    <xsl:template match="/message">
        <Document>
            <CdtrPmtActvtnReq>
                <GrpHdr>
                    <MsgId><xsl:value-of select="block4/field[name='20']/component[@number='1']"/></MsgId>
                    <CreDtTm><xsl:value-of select="current-dateTime()"/></CreDtTm>
                    <NbOfTxs>1</NbOfTxs>
                    <InitgPty><Nm>INITIATING PARTY</Nm></InitgPty>
                </GrpHdr>
                <PmtInf>
                    <PmtInfId><xsl:value-of select="block4/field[name='20']/component[@number='1']"/></PmtInfId>
                    <PmtMtd>TRF</PmtMtd>
                    <Dbtr><Nm>DEBTOR NAME</Nm></Dbtr>
                    <DbtrAcct><Id><Othr><Id>NOTPROVIDED</Id></Othr></Id></DbtrAcct>
                    <DbtrAgt><FinInstnId><BICFI><xsl:value-of select="(block4/field[name='52A']/component[@number='3'], 'BANKUS33XXX')[1]"/></BICFI></FinInstnId></DbtrAgt>
                    <CdtTrfTx>
                        <PmtId>
                            <InstrId><xsl:value-of select="block4/field[name='20']/component[@number='1']"/></InstrId>
                            <EndToEndId>NOTPROVIDED</EndToEndId>
                        </PmtId>
                        <Amt>
                            <InstdAmt><xsl:attribute name="Ccy"><xsl:value-of select="block4/field[name='32A']/component[@number='2']"/></xsl:attribute><xsl:value-of select="translate(block4/field[name='32A']/component[@number='3'], ',', '.')"/></InstdAmt>
                        </Amt>
                        <CdtrAgt><FinInstnId><BICFI><xsl:value-of select="(block4/field[name='57A']/component[@number='3'], 'BANKUS33XXX')[1]"/></BICFI></FinInstnId></CdtrAgt>
                        <Cdtr><Nm><xsl:value-of select="(block4/field[name='59']/component[@number='2'], 'Unknown Creditor')[1]"/></Nm></Cdtr>
                    </CdtTrfTx>
                </PmtInf>
            </CdtrPmtActvtnReq>
        </Document>
    </xsl:template>
</xsl:stylesheet>
