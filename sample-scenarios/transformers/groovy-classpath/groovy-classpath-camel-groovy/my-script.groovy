def parts = body.split(',')
return "Acme Account status is: ${parts[2].toUpperCase()} with value $parts[1]"