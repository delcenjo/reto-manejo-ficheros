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
<link rel="stylesheet" href="css/estilos.css">
</head>
<body>
<h1 style="color: red; text-align: center;">TIPO DE ERROR</h1>
<p style="text-align: center; font-size: 18px; color: #333;"><strong><%= tipoError %></strong></p>
<p style="text-align: center; margin-top: 25px;">
    <a href="TratamientoFich.jsp">Volver al formulario</a>
</p>
</body>
</html>
