<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="2.0"
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
                xmlns:p="urn:iso:std:iso:20022:tech:xsd:pacs.008.001.08"
                xmlns="urn:iso:std:iso:20022:tech:xsd:pacs.008.001.08"
                exclude-result-prefixes="p">
  <xsl:output method="xml" indent="yes" encoding="UTF-8"/>
  <!-- Reads from /envelope/original and /envelope/truncated -->
  <xsl:variable name="orig" select="/envelope/original/p:Document/p:FIToFICstmrCdtTrf"/>
  <xsl:variable name="trunc" select="/envelope/truncated/p:Document/p:FIToFICstmrCdtTrf"/>
  <xsl:template match="/">
    <Document>
      <FIToFICstmrCdtTrf>
        <GrpHdr>
          <!-- Take MsgId from original, rest from truncated header -->
          <MsgId>ENRICHED-<xsl:value-of select="$orig/p:GrpHdr/p:MsgId"/></MsgId>
          <CreDtTm><xsl:value-of select="$orig/p:GrpHdr/p:CreDtTm"/></CreDtTm>
          <NbOfTxs><xsl:value-of select="$orig/p:GrpHdr/p:NbOfTxs"/></NbOfTxs>
          <SttlmInf><SttlmMtd><xsl:value-of select="$orig/p:GrpHdr/p:SttlmInf/p:SttlmMtd"/></SttlmMtd></SttlmInf>
        </GrpHdr>
        <CdtTrfTxInf>
          <PmtId>
            <EndToEndId><xsl:value-of select="$trunc/p:CdtTrfTxInf/p:PmtId/p:EndToEndId"/></EndToEndId>
            <!-- UETR enriched from original -->
            <UETR><xsl:value-of select="$orig/p:CdtTrfTxInf/p:PmtId/p:UETR"/></UETR>
          </PmtId>
          <IntrBkSttlmAmt Ccy="{$orig/p:CdtTrfTxInf/p:IntrBkSttlmAmt/@Ccy}">
            <xsl:value-of select="$orig/p:CdtTrfTxInf/p:IntrBkSttlmAmt"/>
          </IntrBkSttlmAmt>
          <Dbtr><Nm><xsl:value-of select="$trunc/p:CdtTrfTxInf/p:Dbtr/p:Nm"/></Nm></Dbtr>
          <!-- DbtrAcct enriched from original -->
          <DbtrAcct><Id><IBAN><xsl:value-of select="$orig/p:CdtTrfTxInf/p:DbtrAcct/p:Id/p:IBAN"/></IBAN></Id></DbtrAcct>
          <DbtrAgt><FinInstnId><BICFI><xsl:value-of select="$orig/p:CdtTrfTxInf/p:DbtrAgt/p:FinInstnId/p:BICFI"/></BICFI></FinInstnId></DbtrAgt>
          <CdtrAgt><FinInstnId><BICFI><xsl:value-of select="$orig/p:CdtTrfTxInf/p:CdtrAgt/p:FinInstnId/p:BICFI"/></BICFI></FinInstnId></CdtrAgt>
          <Cdtr><Nm><xsl:value-of select="$trunc/p:CdtTrfTxInf/p:Cdtr/p:Nm"/></Nm></Cdtr>
          <CdtrAcct><Id><IBAN><xsl:value-of select="$orig/p:CdtTrfTxInf/p:CdtrAcct/p:Id/p:IBAN"/></IBAN></Id></CdtrAcct>
          <!-- RmtInf enriched from original -->
          <RmtInf><Ustrd><xsl:value-of select="$orig/p:CdtTrfTxInf/p:RmtInf/p:Ustrd"/></Ustrd></RmtInf>
        </CdtTrfTxInf>
      </FIToFICstmrCdtTrf>
    </Document>
  </xsl:template>
</xsl:stylesheet>