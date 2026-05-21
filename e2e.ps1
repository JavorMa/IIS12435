Write-Output '--- LOGIN ---'
curl.exe -s -c cookies.txt -H "Content-Type: application/json" -d '{"username":"admin","password":"admin123"}' http://localhost:8080/api/auth/login | Write-Output
Write-Output '`n--- GET CUSTOM ---'
curl.exe -s -b cookies.txt http://localhost:8080/api/custom/products | Write-Output
Write-Output '`n--- CREATE CUSTOM ---'
curl.exe -s -b cookies.txt -H "Content-Type: application/json" -d '{"name":"ps-e2e","description":"ps-created","price":1.23,"currency":"EUR","category":"e2e","stock":1,"active":true,"attributes":{}}' http://localhost:8080/api/custom/products | Write-Output
Write-Output '`n--- GET CUSTOM AFTER CREATE ---'
curl.exe -s -b cookies.txt http://localhost:8080/api/custom/products | Write-Output
Write-Output '`n--- VALIDATE JSON ---'
curl.exe -s -b cookies.txt -H "Content-Type: application/json" -d '{"name":"v","price":1}' http://localhost:8080/api/v1/products/validate/json | Write-Output
Write-Output '`n--- VALIDATE XML ---'
curl.exe -s -b cookies.txt -H "Content-Type: application/xml" -d '<product><name>v</name><price>1</price></product>' http://localhost:8080/api/v1/products/validate/xml | Write-Output
Write-Output '`n--- IMPORT JSON ---'
curl.exe -s -b cookies.txt -H "Content-Type: application/json" -d '{"name":"imp-ps","price":3}' http://localhost:8080/api/v1/products/import/json | Write-Output
Write-Output '`n--- IMPORT XML ---'
curl.exe -s -b cookies.txt -H "Content-Type: application/xml" -d '<product><name>imp-xml-ps</name><price>4</price></product>' http://localhost:8080/api/v1/products/import/xml | Write-Output
Write-Output '`n--- SOAP SEARCH ---'
curl.exe -s -b cookies.txt "http://localhost:8080/api/soap/products/search?term=Premium" | Write-Output
Write-Output '`n--- GRAPHQL ---'
curl.exe -s -b cookies.txt -H "Content-Type: application/json" -d '{"query":"query { products { id name price category } }"}' http://localhost:8080/graphql | Write-Output
Write-Output '`n--- LOGOUT ---'
curl.exe -s -b cookies.txt -X POST http://localhost:8080/api/auth/logout | Write-Output
Write-Output 'E2E done.'
