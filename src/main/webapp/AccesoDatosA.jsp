<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="java.util.List" %>
<%@ page import="java.util.ArrayList" %>

<%!
    // Método auxiliar para evitar problemas básicos de HTML con los datos mostrados
    private String correctorDatosHtml(String valor) {
        if (valor == null) return "";

        return valor.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
%>

<%
    // Datos recibidos desde ServletFich.java
    List<String> encabezado = (List<String>) request.getAttribute("strEncabeado");
    List<List<String>> datosCuerpo = (List<List<String>>) request.getAttribute("datosTabla");

    // si los servlets no envían datos, evitamos un posible  NullPointerException aquí
    if (encabezado == null) {
    	encabezado = new ArrayList<String>();
    }

    if (datosCuerpo == null) {
    	datosCuerpo = new ArrayList<List<String>>();
    }
%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>DATOS</title>
</head>
<body>

    <h2 style="text-align: center;">DATOS</h2>
    <br>

    <%
        if (encabezado.isEmpty()) {
    %>
        <p>No hay datos disponibles para mostrar.</p>
    <%
        } else {
    %>
        <table border="1">
            <tr>
                <%
                    // Cabeceras de la tabla
                    for (String cabeza : encabezado) {
                %>
                    <th><%= correctorDatosHtml(cabeza) %></th>
                <%
                    }
                %>
            </tr>

            <%
                if (datosCuerpo.isEmpty()) {
            %>
                <tr>
                    <td colspan="<%= encabezado.size() %>">No hay registros disponibles.</td>
                </tr>
            <%
                } else {
                    // Filas de datos
                    for (List<String> fila : datosCuerpo) {
            %>
                <tr>
                    <%
                        for (int i = 0; i < encabezado.size(); i++) {
                            String celda = "";
                            if (fila != null && i < fila.size()) celda = fila.get(i);
                    %>
                        <td><%= correctorDatosHtml(celda) %></td>
                    <%
                        }
                    %>
                </tr>
            <%
                    }
                }
            %>
        </table>
    <%
        }
    %>

</body>
</html>