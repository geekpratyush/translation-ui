<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="2.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns="urn:iso:std:iso:20022:tech:xsd:pacs.029.001.02">

    <xsl:output method="xml" indent="yes" encoding="UTF-8"/>

    <xsl:template match="/message">
        <Document>
            <MulSttlmReq>
                <GrpHdr>
                    <MsgId><xsl:value-of select="(block3/tag[name='108']/value, block4/field[name='20']/component[@number='1'])[1]"/></MsgId>
                    <CreDtTm><xsl:value-of select="current-dateTime()"/></CreDtTm>
                    <NbOfSttlmReqs>1</NbOfSttlmReqs>
                </GrpHdr>
                <SttlmReq>
                    <InstrId><xsl:value-of select="block4/field[name='20']/component[@number='1']"/></InstrId>
                    <NbOfMvmntRcrds>2</NbOfMvmntRcrds>
                    <MvmntRcrd>
                        <Id>MVMNT-1</Id>
                        <Amt>
                            <Amt Ccy="EUR">0.00</Amt>
                            <CdtDbt>CRDT</CdtDbt>
                        </Amt>
                    </MvmntRcrd>
                    <MvmntRcrd>
                        <Id>MVMNT-2</Id>
                        <Amt>
                            <Amt Ccy="EUR">0.00</Amt>
                            <CdtDbt>DBIT</CdtDbt>
                        </Amt>
                    </MvmntRcrd>
                </SttlmReq>
            </MulSttlmReq>
        </Document>
    </xsl:template>

</xsl:stylesheet>
