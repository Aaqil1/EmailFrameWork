drop table if exists "public"."params";
drop table if exists "public"."view";
drop table if exists "public"."user_preference";

CREATE TABLE "public"."view"(
view_id SERIAL PRIMARY KEY,
view_name varchar(100) NOT NULL,
underlying_sql varchar(2000),
created_on timestamp NOT NULL,
created_by varchar(10) NOT NULL
);

CREATE TABLE "public"."params"(
view_id INTEGER REFERENCES view(VIEW_ID),
param_label varchar(100) NOT NULL,
param_name varchar(100) NOT NULL,
param_type varchar(100) NOT NULL,
is_mandatory char(1) NOT NULL,
default_value_sql varchar(1000),
value_lookup_sql varchar(1000),
underlying_sql_filter varchar(1000),
created_on timestamp NOT NULL,
created_by varchar(10) NOT NULL,
PRIMARY KEY (view_id,param_name) 
);

CREATE TABLE "public"."user_preference"(
user_id varchar(100) NOT NULL,
view_id INTEGER NOT NULL,
param_name varchar(100) NOT NULL,
param_value varchar(100) NOT NULL,
created_on timestamp NOT NULL,
PRIMARY KEY (user_id,view_id,param_name) 
);

INSERT INTO "public"."view" (view_name,underlying_sql,created_on,created_by) 
VALUES ('DW Client Sub Account',
'SELECT NAME, ACCT_NBR, GSEC_CLIENT_NBR, SHORT_NAME, SBS_MARGIN, DVP, DATE_OPENED, DATE_CLOSED FROM SUB_ACCOUNT WHERE CLIENT_FUND_NBR = :clientFundNbr',
CURRENT_TIMESTAMP,'SD100116');

INSERT INTO "public"."view" (view_name,underlying_sql,created_on,created_by) 
VALUES ('DW Broker Mapping',
'SELECT FundAccount,NAME,CounterpartyNickname,AccountNumber,CounterpartyName,DTCCode,NSCCSymbol,CounterpartyId,ID FROM V_FUND_CPTY_MAPPING WHERE FundAccount = :fundAccount',
CURRENT_TIMESTAMP,'SD100116');

INSERT INTO "public"."view" (view_name,underlying_sql,created_on,created_by) 
VALUES ('P3 Position Query',
'SELECT ACCT_NBR,CUSIP_NUMBER,ACCT_TYPE,TRADE_QUANTITY as TradeDateQuantity,SETTLE_QUANTITY as SettleDateQuantity, CCURRENCY as Currency FROM P3_data..POSMST WHERE FIRM_NBR=:firmNbr',
CURRENT_TIMESTAMP,'SD100116');

INSERT INTO "public"."view" (view_name,underlying_sql,created_on,created_by) 
VALUES ('P3 Cash Journals',
'SELECT ACCT_NBR,CCURRENCY,SOURCE_PROGRAM,DIVIDEND_CUSIP_NUMBER,DESCRIPTION,AMOUNT,ACCT_TYPE,CONVERT(VARCHAR(10),ENTRY_FULL_DATE,101) as ENTRY_DATE,SEQ_NBR,CONVERT(VARCHAR(10),TRADE_DATE,101) as TRADE_DATE,TRADE_NBR,REC_TYPE,ENTRY_TYPE,USERID,TERMINAL_ID,ENT_DATE,DIVTAX_TYPE,WIHTAX_IND,MERGE_ENTRY,HOLD_FLAG FROM P3_data..CSHDTL WHERE FIRM_NBR =:firmNbr  AND SOURCE_PROGRAM IN (''DIVADJ'', ''DIVPIA'')  AND ACCT_TYPE NOT IN (''0'', ''8'', ''9'')',
CURRENT_TIMESTAMP,'SD100116');

INSERT INTO "public"."view" (view_name,underlying_sql,created_on,created_by) 
VALUES ('P3 Trade Query',
'SELECT t.Cancel, t.ACCT_NBR AS ''Acct'', t.CUSIP_NUMBER AS ''Cusip'', t.BUY_SELL AS ''B/S'', t.MARKET AS ''Mkt'', t.TRAN_NBR AS ''Trd#'', t.TRADE_FULL_DATE AS ''TrdDt'', t.SETTLE_FULL_DATE AS ''StlDt'',t.ENTRY_DATE AS ''EntryDt'', t.QUANTITY AS ''Qty'', t.PRINCIPAL_AMOUNT AS ''Principal'', t.TRADE_INTEREST AS ''Interest'', t.NET_AMOUNT AS ''Net'', t.PRICE AS ''Price'', t.FACTOR AS ''Factor'', t.COUPON_EQUIV_YIELD AS ''CouponYield'',t.FACTOR_DATE AS ''FactorDt'', t.TRAILER AS ''Trailer'', t.ORIGINAL_TRADE_NBR AS ''OrigTradeNbr'', t.CONTRA_ACCT_NBR_1 AS ''Contra'', t.FRONT_ACCT_NBR AS ''FrontAcct'', t.USERID AS ''UserID'', t.ENTERED_BY AS ''EnteredBy'',t.RR, t.CCURRENCY AS ''CCY'' FROM #tmpN t',
CURRENT_TIMESTAMP,'SD100116');

INSERT INTO "public"."view" (view_name,underlying_sql,created_on,created_by) 
VALUES ('Verition - T-0 Positions in Prime',
'SELECT CUSIP_NUMBER,ACCT_NBR, CASE WHEN ACCT_TYPE=''2'' THEN ''MARGIN'' WHEN ACCT_TYPE=''3'' THEN ''SHORT'' WHEN ACCT_TYPE=''4'' THEN ''CASH TRADES TO BE REPO'' ELSE ACCT_TYPE END as ACCT_TYPE_NAME, convert(varchar,cast(SUM(TRADE_QUANTITY) as money),1) as TRADE_QUANTITY FROM POSMST WHERE FIRM_NBR=''32'' AND    ACCT_NBR IN (''32500009'') GROUP BY CUSIP_NUMBER,ACCT_NBR,  CASE WHEN ACCT_TYPE=''2'' THEN ''MARGIN'' WHEN ACCT_TYPE=''3'' THEN ''SHORT'' WHEN ACCT_TYPE=''4'' THEN ''CASH TRADES TO BE REPO'' ELSE ACCT_TYPE END HAVING SUM(TRADE_QUANTITY) <> 0 ORDER BY CUSIP_NUMBER,ACCT_NBR,ACCT_TYPE_NAME',
CURRENT_TIMESTAMP,'SD100116');

INSERT INTO "public"."view" (view_name,underlying_sql,created_on,created_by) 
VALUES ('Client Non-financing fees',
'exec CPB_BILLING_NEW..CPBBillingGetClientDetailReport :accountNbr, :currentBizDate',
CURRENT_TIMESTAMP,'SD100116');



INSERT INTO "public"."params" (view_id,param_label,param_name,param_type,is_mandatory,default_value_sql,value_lookup_sql,underlying_sql_filter,created_on,created_by) 
VALUES (1,'Client Fund Number','clientFundNbr','TEXT','Y','','','',CURRENT_TIMESTAMP,'SD100116');

INSERT INTO "public"."params" (view_id,param_label,param_name,param_type,is_mandatory,default_value_sql,value_lookup_sql,underlying_sql_filter,created_on,created_by) 
VALUES (2,'Fund Account','fundAccount','TEXT','Y','','','',CURRENT_TIMESTAMP,'SD100116');

INSERT INTO "public"."params" (view_id,param_label,param_name,param_type,is_mandatory,default_value_sql,value_lookup_sql,underlying_sql_filter,created_on,created_by) 
VALUES (3,'Firm Number','firmNbr','TEXT','Y','SELECT ''35''','SELECT firmNbr FROM(VALUES(''31''),(''32''),(''35''))AS STATIC (firmNbr)','',CURRENT_TIMESTAMP,'SD100116');

INSERT INTO "public"."params" (view_id,param_label,param_name,param_type,is_mandatory,default_value_sql,value_lookup_sql,underlying_sql_filter,created_on,created_by) 
VALUES (3,'Account Number','accountNbr','TEXT','N','','','AND ACCT_NBR =:accountNbr',CURRENT_TIMESTAMP,'SD100116');

INSERT INTO "public"."params" (view_id,param_label,param_name,param_type,is_mandatory,default_value_sql,value_lookup_sql,underlying_sql_filter,created_on,created_by) 
VALUES (3,'Cusip Number','cusipNumber','TEXT','N','','','AND CUSIP_NUMBER =:cusipNumber',CURRENT_TIMESTAMP,'SD100116');

INSERT INTO "public"."params" (view_id,param_label,param_name,param_type,is_mandatory,default_value_sql,value_lookup_sql,underlying_sql_filter,created_on,created_by) 
VALUES (4,'Firm Number','firmNbr','TEXT','Y','SELECT ''35''','SELECT firmNbr FROM(VALUES(''31''),(''32''),(''35''))AS STATIC (firmNbr)','',CURRENT_TIMESTAMP,'SD100116');

INSERT INTO "public"."params" (view_id,param_label,param_name,param_type,is_mandatory,default_value_sql,value_lookup_sql,underlying_sql_filter,created_on,created_by) 
VALUES (4,'Entry Date Start','entryDateStart','DATE','Y','select CONVERT(DATE,KNOW_DATE) from CPB_DW_PROD..REPORT_BUSINESS_DATES WHERE PERIOD=''DAILY'' and STATUS=''PREV'' ORDER BY KNOW_DATE DESC','','AND ENTRY_FULL_DATE >=:entryDateStart',CURRENT_TIMESTAMP,'SD100116');

INSERT INTO "public"."params" (view_id,param_label,param_name,param_type,is_mandatory,default_value_sql,value_lookup_sql,underlying_sql_filter,created_on,created_by) 
VALUES (4,'Entry Date End','entryDateEnd','DATE','Y','select CONVERT(DATE,KNOW_DATE) from CPB_DW_PROD..REPORT_BUSINESS_DATES WHERE PERIOD=''DAILY'' and STATUS=''CURR''','','AND ENTRY_FULL_DATE <=:entryDateEnd',CURRENT_TIMESTAMP,'SD100116');

INSERT INTO "public"."params" (view_id,param_label,param_name,param_type,is_mandatory,default_value_sql,value_lookup_sql,underlying_sql_filter,created_on,created_by) 
VALUES (4,'Account Number','accountNbr','TEXT','Y','','','AND ACCT_NBR =:accountNbr',CURRENT_TIMESTAMP,'SD100116');

INSERT INTO "public"."params" (view_id,param_label,param_name,param_type,is_mandatory,default_value_sql,value_lookup_sql,underlying_sql_filter,created_on,created_by) 
VALUES (4,'Cusip Number','cusipNumber','TEXT','N','','','AND DIVIDEND_CUSIP_NUMBER=:cusipNumber',CURRENT_TIMESTAMP,'SD100116');

INSERT INTO "public"."params" (view_id,param_label,param_name,param_type,is_mandatory,default_value_sql,value_lookup_sql,underlying_sql_filter,created_on,created_by) 
VALUES (5,'Firm Number','firmNbr','TEXT','Y','SELECT ''35''','SELECT firmNbr FROM(VALUES(''31''),(''32''),(''35''))AS STATIC (firmNbr)','',CURRENT_TIMESTAMP,'SD100116');

INSERT INTO "public"."params" (view_id,param_label,param_name,param_type,is_mandatory,default_value_sql,value_lookup_sql,underlying_sql_filter,created_on,created_by) 
VALUES (5,'Trade Date Start','tradeDateStart','DATE','N','select CONVERT(DATE,KNOW_DATE) from CPB_DW_PROD..REPORT_BUSINESS_DATES WHERE PERIOD=''DAILY'' and STATUS=''PREV'' ORDER BY KNOW_DATE DESC','','AND t.TRADE_FULL_DATE >= :tradeDateStart',CURRENT_TIMESTAMP,'SD100116');

INSERT INTO "public"."params" (view_id,param_label,param_name,param_type,is_mandatory,default_value_sql,value_lookup_sql,underlying_sql_filter,created_on,created_by) 
VALUES (5,'Trade Date End','tradeDateEnd','DATE','N','select CONVERT(DATE,KNOW_DATE) from CPB_DW_PROD..REPORT_BUSINESS_DATES WHERE PERIOD=''DAILY'' and STATUS=''CURR''','','AND t.TRADE_FULL_DATE<= :tradeDateEnd',CURRENT_TIMESTAMP,'SD100116');

INSERT INTO "public"."params" (view_id,param_label,param_name,param_type,is_mandatory,default_value_sql,value_lookup_sql,underlying_sql_filter,created_on,created_by) 
VALUES (5,'Entry Date Start','entryDateStart','DATE','N','select CONVERT(DATE,KNOW_DATE) from CPB_DW_PROD..REPORT_BUSINESS_DATES WHERE PERIOD=''DAILY'' and STATUS=''PREV'' ORDER BY KNOW_DATE DESC','','AND t.ENTRY_DATE  >= :entryDateStart',CURRENT_TIMESTAMP,'SD100116');
 
INSERT INTO "public"."params" (view_id,param_label,param_name,param_type,is_mandatory,default_value_sql,value_lookup_sql,underlying_sql_filter,created_on,created_by) 
VALUES (5,'Entry Date End','entryDateEnd','DATE','N','select CONVERT(DATE,KNOW_DATE) from CPB_DW_PROD..REPORT_BUSINESS_DATES WHERE PERIOD=''DAILY'' and STATUS=''CURR''','','AND t.ENTRY_DATE<= :entryDateEnd',CURRENT_TIMESTAMP,'SD100116');

INSERT INTO "public"."params" (view_id,param_label,param_name,param_type,is_mandatory,default_value_sql,value_lookup_sql,underlying_sql_filter,created_on,created_by) 
VALUES (5,'Account Number','accountNbr','TEXT','N','','','AND t.ACCT_NBR = :accountNbr',CURRENT_TIMESTAMP,'SD100116');

INSERT INTO "public"."params" (view_id,param_label,param_name,param_type,is_mandatory,default_value_sql,value_lookup_sql,underlying_sql_filter,created_on,created_by) 
VALUES (5,'Cusip Number','cusipNumber','TEXT','N','','','AND t.CUSIP_NUMBER = :cusipNumber',CURRENT_TIMESTAMP,'SD100116');

INSERT INTO "public"."params" (view_id,param_label,param_name,param_type,is_mandatory,default_value_sql,value_lookup_sql,underlying_sql_filter,created_on,created_by) 
VALUES (6,'Account Number','accountNbr','TEXT','Y','','','',CURRENT_TIMESTAMP,'SD100116');

INSERT INTO "public"."params" (view_id,param_label,param_name,param_type,is_mandatory,default_value_sql,value_lookup_sql,underlying_sql_filter,created_on,created_by) 
VALUES (6,'Current Business Date','currentBizDate','DATE','Y','select CONVERT(DATE,KNOW_DATE) from CPB_DW_PROD..REPORT_BUSINESS_DATES WHERE PERIOD=''DAILY'' and STATUS=''CURR''','','',CURRENT_TIMESTAMP,'SD100116');




