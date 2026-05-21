<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="2.0"
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
                xmlns:p="urn:iso:std:iso:20022:tech:xsd:pacs.008.001.08"
                xmlns="urn:iso:std:iso:20022:tech:xsd:pacs.008.001.08"
                exclude-result-prefixes="p">
  <xsl:output method="xml" indent="yes" encoding="UTF-8"/>
  <xsl:variable name="orig" select="/envelope/original/p:Document/p:FIToFICstmrCdtTrf"/>
  <xsl:variable name="trunc" select="/envelope/truncated/p:Document/p:FIToFICstmrCdtTrf"/>
  <xsl:template match="/">
    <Document>
      <FIToFICstmrCdtTrf>
        <GrpHdr>
          <MsgId>PACS-ENRICHED-<xsl:value-of select="$orig/p:GrpHdr/p:MsgId"/></MsgId>
          <CreDtTm><xsl:value-of select="$orig/p:GrpHdr/p:CreDtTm"/></CreDtTm>
          <NbOfTxs><xsl:value-of select="$orig/p:GrpHdr/p:NbOfTxs"/></NbOfTxs>
        </GrpHdr>
        <CdtTrfTxInf>
          <PmtId>
            <EndToEndId><xsl:value-of select="$trunc/p:CdtTrfTxInf/p:PmtId/p:EndToEndId"/></EndToEndId>
            <UETR><xsl:value-of select="$orig/p:CdtTrfTxInf/p:PmtId/p:UETR"/></UETR>
          </PmtId>
          <IntrBkSttlmAmt Ccy="{$trunc/p:CdtTrfTxInf/p:IntrBkSttlmAmt/@Ccy}">
            <xsl:value-of select="$trunc/p:CdtTrfTxInf/p:IntrBkSttlmAmt"/>
          </IntrBkSttlmAmt>
          <Dbtr>
            <Nm><xsl:value-of select="$trunc/p:CdtTrfTxInf/p:Dbtr/p:Nm"/></Nm>
            <PstlAdr>
              <xsl:copy-of select="$orig/p:CdtTrfTxInf/p:Dbtr/p:PstlAdr/*"/>
            </PstlAdr>
          </Dbtr>
          <DbtrAcct>
            <xsl:copy-of select="$orig/p:CdtTrfTxInf/p:DbtrAcct/*"/>
          </DbtrAcct>
          <DbtrAgt>
            <xsl:copy-of select="$orig/p:CdtTrfTxInf/p:DbtrAgt/*"/>
          </DbtrAgt>
          <CdtrAgt>
            <xsl:copy-of select="$orig/p:CdtTrfTxInf/p:CdtrAgt/*"/>
          </CdtrAgt>
          <Cdtr>
            <Nm><xsl:value-of select="$trunc/p:CdtTrfTxInf/p:Cdtr/p:Nm"/></Nm>
            <PstlAdr>
              <xsl:copy-of select="$orig/p:CdtTrfTxInf/p:Cdtr/p:PstlAdr/*"/>
            </PstlAdr>
          </Cdtr>
          <CdtrAcct>
            <xsl:copy-of select="$orig/p:CdtTrfTxInf/p:CdtrAcct/*"/>
          </CdtrAcct>
          <RmtInf>
            <xsl:copy-of select="$orig/p:CdtTrfTxInf/p:RmtInf/*"/>
          </RmtInf>
        </CdtTrfTxInf>
      </FIToFICstmrCdtTrf>
    </Document>
  </xsl:template>
</xsl:stylesheet>