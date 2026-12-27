mvn -pl . clean install & ^
mvn -pl payment-sandbox-sdk clean install & ^
mvn -pl payment-sandbox-admin-plugin clean install -Pexport,\!test & ^
mvn -pl payment-sandbox-web-plugin clean install -Pexport,\!test & ^
ezy.bat package & ^
ezy.bat export
