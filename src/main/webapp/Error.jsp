<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
    String tipoError = (String) request.getAttribute("tipoError");
    if (tipoError == null || tipoError.trim().isEmpty()) {
        tipoError = "Error desconocido al procesar la peticion";
    }
%>
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<title>Error</title>
</head>
<body>
<h1 align="center"><font color="red">TIPO DE ERROR</font></h1>
<p align="center"><b><%= tipoError %></b></p>
<p align="center">
    <a href="TratamientoFich.jsp">Volver al formulario</a>
</p>
</body>
</html>
