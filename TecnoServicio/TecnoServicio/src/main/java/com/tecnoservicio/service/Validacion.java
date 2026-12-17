package com.tecnoservicio.service;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class Validacion {
    private Validacion() {}
    public static String texto(String value, String label, int max) {
        String s=value==null?"":value.trim();
        if(s.isEmpty()) throw new IllegalArgumentException(label+" es obligatorio.");
        if(s.length()>max) throw new IllegalArgumentException(label+" excede "+max+" caracteres.");
        return s;
    }
    public static String codigo(String value,String label) {
        String s=texto(value,label,25);
        if(!s.matches("[A-Za-z0-9_-]+")) throw new IllegalArgumentException(label+": use letras, números, guiones o guion bajo.");
        return s;
    }
    public static String telefono(String value) {
        String s=texto(value,"Teléfono",25);
        if(!s.matches("[+0-9 ()-]{7,25}") || s.replaceAll("[^0-9]","").length()<7) throw new IllegalArgumentException("Teléfono inválido.");
        return s;
    }
    public static BigDecimal dinero(String value,String label,boolean required) {
        String s=value==null?"":value.trim();
        if(s.isEmpty()&&!required) return null;
        try { BigDecimal n=new BigDecimal(s); validarDinero(n,label,true); return n; }
        catch(NumberFormatException e) { throw new IllegalArgumentException(label+": ingrese un número válido (ej. 850.50)."); }
    }
    public static void validarDinero(BigDecimal n,String label,boolean required) {
        if(n==null) { if(required) throw new IllegalArgumentException(label+" es obligatorio."); return; }
        if(n.signum()<0 || n.scale()>2 || n.compareTo(new BigDecimal("9999999999.99"))>0) throw new IllegalArgumentException(label+": use un costo no negativo con máximo dos decimales.");
    }
    public static void fechas(LocalDate inicio,LocalDate fin) {
        if(inicio!=null && fin!=null && fin.isBefore(inicio)) throw new IllegalArgumentException("La fecha final no puede ser anterior a la inicial.");
    }
}
