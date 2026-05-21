<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="2.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns="urn:iso:std:iso:20022:tech:xsd:pain.008.001.12">
    <xsl:output method="xml" indent="yes" encoding="UTF-8"/>
    <xsl:template match="/message">
        <Document>
            <CstmrDrctDbtInitn>
                <GrpHdr>
                    <MsgId><xsl:value-of select="block4/field[name='20']/component[@number='1']"/></MsgId>
                    <CreDtTm><xsl:value-of select="current-dateTime()"/></CreDtTm>
                    <NbOfTxs>1</NbOfTxs>
                    <InitgPty><Nm><xsl:value-of select="block4/field[name='50L']/component[@number='1']"/></Nm></InitgPty>
                </GrpHdr>
                <PmtInf>
                    <PmtInfId><xsl:value-of select="block4/field[name='20']/component[@number='1']"/></PmtInfId>
                    <PmtMtd>DD</PmtMtd>
                    <NbOfTxs>1</NbOfTxs>
                    <ReqdColltnDt><xsl:variable name="d" select="block4/field[name='30']/component[@number='1']"/><xsl:value-of select="concat('20', substring($d,1,2), '-', substring($d,3,2), '-', substring($d,5,2))"/></ReqdColltnDt>
                    <Cdtr><Nm><xsl:value-of select="block4/field[name='50L']/component[@number='1']"/></Nm></Cdtr>
                    <CdtrAcct><Id><Othr><Id>NOTPROVIDED</Id></Othr></Id></CdtrAcct>
                    <CdtrAgt><FinInstnId><BICFI><xsl:value-of select="(block4/field[name='52A']/component[@number='3'], 'BANKUS33XXX')[1]"/></BICFI></FinInstnId></CdtrAgt>
                    <DrctDbtTxInf>
                        <PmtId>
                            <InstrId><xsl:value-of select="block4/field[name='20']/component[@number='1']"/></InstrId>
                            <EndToEndId>NOTPROVIDED</EndToEndId>
                        </PmtId>
                        <InstdAmt><xsl:attribute name="Ccy"><xsl:value-of select="block4/field[name='32B']/component[@number='1']"/></xsl:attribute><xsl:value-of select="translate(block4/field[name='32B']/component[@number='2'], ',', '.')"/></InstdAmt>
                        <DrctDbtTx><MndtRltdInf><MndtId>MANDATE-NOT-FOUND</MndtId></MndtRltdInf></DrctDbtTx>
                        <DbtrAgt><FinInstnId><BICFI>BANKUS33XXX</BICFI></FinInstnId></DbtrAgt>
                        <Dbtr><Nm><xsl:value-of select="(block4/field[name='59']/component[@number='1'], 'Unknown Debtor')[1]"/></Nm></Dbtr>
                        <DbtrAcct><Id><Othr><Id>NOTPROVIDED</Id></Othr></Id></DbtrAcct>
                    </DrctDbtTxInf>
                </PmtInf>
            </CstmrDrctDbtInitn>
        </Document>
    </xsl:template>
</xsl:stylesheet>
