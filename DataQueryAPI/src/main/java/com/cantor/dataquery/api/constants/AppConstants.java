package com.cantor.dataquery.api.constants;

public class AppConstants {

	public static final String APP_CONTEXT = "/api/grid";
	public static final String INDEX_PAGE_TEXT = "Index Page for Data Query API!";

	// Cache Names
	public static final String VIEW_PARAMS_MAP = "cacheViewParamsMap";
	public static final int CACHE_EXPIRATION_TIME = 15; //minutes

	// View Names
	public static final String DW_CLIENT_SUB_ACCOUNT = "DW Client Sub Account";
	public static final String DW_BROKER_MAPPING = "DW Broker Mapping";
	public static final String P3_POSITION_QUERY = "P3 Position Query";
	public static final String P3_CASH_JOURNALS_QUERY = "P3 Cash Journals";
	public static final String P3_TRADE_QUERY = "P3 Trade Query";
	public static final String T0_POSITIONS_IN_PRIME = "Verition - T-0 Positions in Prime";
	public static final String CLIENT_NON_FINANCING_FEES = "Client Non-financing fees";

	// SQL Params
	public static final String PARAM_CLIENT_FUND_NBR = "clientFundNbr";
	public static final String PARAM_FUND_ACCOUNT = "fundAccount";
	public static final String PARAM_FIRM_NBR = "firmNbr";
	public static final String PARAM_ENTRY_DATE_START = "entryDateStart";
	public static final String PARAM_ENTRY_DATE_END = "entryDateEnd";
	public static final String PARAM_TRADE_DATE_START = "tradeDateStart";
	public static final String PARAM_TRADE_DATE_END = "tradeDateEnd";
	public static final String PARAM_ACCOUNT_NBR = "accountNbr";
	public static final String PARAM_CUSIP_NUMBER = "cusipNumber";
	public static final String PARAM_CUR_BIZ_DATE = "currentBizDate";

	public static final Boolean ENABLE_INPUT_FORMATTING = false;
	public static final String INPUT_DATE_FORMAT = "yyyy-MM-dd";

	// Validation Messgaes
	public static final String DW_CLIENT_SUB_ACCOUNT_MSG = "clientFundNbr is mandatory field!";
	public static final String DW_BROKER_MAPPING_MSG = "fundAccount is mandatory field!";
	public static final String P3_POSITION_QUERY_MSG = "accountNbr/cusipNumber/both must be specified!";
	public static final String P3_CASH_JOURNALS_QUERY_MSG = "Date range and accountNbr is required!";
	public static final String P3_TRADE_QUERY_MSG = "One of the date ranges and accountNbr/cusipNumber/both must be specified!";
	public static final String CLIENT_NON_FINANCING_FEES_MSG = "accountNbr and Date fields are mandatory! ";

	// Portal SQLs
	public static final String AllViewsSQL = "SELECT VIEW_ID,VIEW_NAME,UNDERLYING_SQL,CREATED_ON,CREATED_BY FROM VIEW";
	public static final String ViewsSQL = "SELECT VIEW_ID,VIEW_NAME,UNDERLYING_SQL,CREATED_ON,CREATED_BY FROM VIEW WHERE VIEW_NAME=:viewName";
	public static final String AllParamsSQL = "SELECT VIEW_ID,PARAM_LABEL,PARAM_NAME,PARAM_TYPE,IS_MANDATORY,DEFAULT_VALUE_SQL,VALUE_LOOKUP_SQL,UNDERLYING_SQL_FILTER,CREATED_ON,CREATED_BY FROM PARAMS";
	public static final String ParamsSQL = "SELECT p.VIEW_ID,p.PARAM_LABEL,p.PARAM_NAME,p.PARAM_TYPE,p.IS_MANDATORY,p.DEFAULT_VALUE_SQL,p.VALUE_LOOKUP_SQL,p.UNDERLYING_SQL_FILTER,p.CREATED_ON,p.CREATED_BY FROM PARAMS p, VIEW v WHERE p.VIEW_ID=v.VIEW_ID AND v.VIEW_NAME=:viewName";
	public static final String UserPreferencesSQL = "select v.view_name,up.param_name,up.param_value from user_preference up, view v where up.view_id=v.view_id and up.user_id=:userId";
	public static final String UserPreferencesMergeSQL = "INSERT INTO  user_preference (user_id,view_id,param_name,param_value,created_on)VALUES(:userId,:viewId,:paramName,:paramValue,CURRENT_TIMESTAMP)ON CONFLICT(user_id,view_id,param_name) DO UPDATE SET param_value = :paramValue ,created_on=CURRENT_TIMESTAMP";

	// P3 Trade SQLs
	public static final String P3_TRADE_SQL1 = "SELECT 'N' AS 'Cancel', t.ACCT_NBR,t.CUSIP_NUMBER,t.BUY_SELL,t.MARKET,t.TRAN_NBR,t.TRADE_FULL_DATE,t.SETTLE_FULL_DATE,t.ENTRY_DATE,t.QUANTITY,t.PRINCIPAL_AMOUNT,t.TRADE_INTEREST,t.NET_AMOUNT,t.PRICE,t.FACTOR,t.COUPON_EQUIV_YIELD,t.FACTOR_DATE,t.TRAILER,t.ORIGINAL_TRADE_NBR,t.CONTRA_ACCT_NBR_1,t.FRONT_ACCT_NBR,t.USERID,t.ENTERED_BY,t.OFFICE + t.REGISTERED_REP AS 'RR',t.CCURRENCY INTO #tmpN FROM P3_data..TRDDTL t WHERE t.FIRM_NBR =:firmNbr AND t.BUY_SELL IN ('S','B')";
	public static final String P3_TRADE_SQL2 = "SELECT 'Y' AS 'Cancel',t.CUSIP_NUMBER,t.BUY_SELL,t.MARKET,t.TRAN_NBR,t.QUANTITY INTO #tmpY FROM P3_data..TRDDTL t WHERE t.FIRM_NBR =:firmNbr AND t.BUY_SELL IN ('C','T')";
	public static final String P3_TRADE_SQL3 = "UPDATE  #tmpN SET n.Cancel = y.Cancel FROM #tmpY y,#tmpN n WHERE n.MARKET = y.MARKET AND n.TRAN_NBR = y.TRAN_NBR AND n.CUSIP_NUMBER = y.CUSIP_NUMBER AND ABS (n.QUANTITY) = ABS (y.QUANTITY)";
	public static final String P3_TRADE_SQL4 = "DROP TABLE #tmpN";
	public static final String P3_TRADE_SQL5 = "DROP TABLE #tmpY";

	public static final int JDBC_TEMPLATE_MAX_ROWS = 75000;
	public static final int JDBC_TEMPLATE_QUERY_TIMEOUT = 60; // 1minute

	public static final String DECIMAL_FORMAT = "##,###,###,###.##";
	public static final Boolean ENABLE_DECIMAL_FORMAT = false;

	// Result Map Keys
	public static final String COLUMN_DEFS = "columnDefs";
	public static final String ROW_DATA = "rowData";

	// Login and Request Headers from Proxy.
	public static final String Header_RequestId = "X-cpsportal-req-id";
	public static final String Header_LoginId = "X-cpsportal-loginid";

	// User Profile Headers from Proxy.
	public static final String Header_UserLastName = "X-cpsportal-user-lastname";
	public static final String Header_UserFirstName = "X-cpsportal-user-firstname";
	public static final String Header_UserEmail = "X-cpsportal-user-email";
	public static final String Header_UserTelephoneNum = "X-cpsportal-user-tel";
	public static final String Header_UserWorkTitle = "X-cpsportal-user-title";
	public static final String Header_UserCountry = "X-cpsportal-user-country";
	public static final String Header_UserStreetAddr = "X-cpsportal-user-streetaddr";
	public static final String Header_UserCompanyName = "X-cpsportal-user-company";

}
