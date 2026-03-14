package com.prueba.tecnica.util;

public class Constantes {

    private Constantes() {}

    public static final String COD_EXITO        = "00";
    public static final String COD_ERROR        = "01";
    public static final String COD_INVALIDO     = "02";
    public static final String COD_ERROR_GENERICO = "99";

    public static final String MSG_EXITO                    = "Éxito";
    public static final String MSG_ERROR_INTERNO            = "Error interno del servidor";

    public static final String MSG_TARJETA_NO_EXISTE        = "Tarjeta no existe";
    public static final String MSG_VALIDACION_INVALIDA      = "Número de validación inválido";
    public static final String MSG_TARJETA_ELIMINADA        = "Se ha eliminado la tarjeta";
    public static final String MSG_TARJETA_NO_ELIMINADA     = "No se ha eliminado la tarjeta";

    public static final String MSG_TARJETA_NO_ENROLADA       = "Tarjeta no enrolada";
    public static final String MSG_COMPRA_EXITOSA           = "Compra exitosa";
    public static final String MSG_REFERENCIA_INVALIDA      = "Numero de referencia inválido";
    public static final String MSG_NO_SE_PUEDE_ANULAR       = "No se puede anular transacción";
    public static final String MSG_COMPRA_ANULADA           = "Compra anulada";

    public static final String ESTADO_TARJETA_CREADA        = "CREADA";
    public static final String ESTADO_TARJETA_ENROLADA       = "ENROLADA";
    public static final String ESTADO_TARJETA_INACTIVA      = "INACTIVA";

    public static final String ESTADO_TX_APROBADA           = "APROBADA";
    public static final String ESTADO_TX_RECHAZADA          = "RECHAZADA";
    public static final String ESTADO_TX_ANULADA            = "ANULADA";
    public static final String ESTADO_TX_APROBADA_LABEL     = "Aprobada";

    public static final String MSG_VAL_PAN        = "El PAN debe contener solo dígitos (16 a 19)";
    public static final String MSG_VAL_TELEFONO   = "El teléfono debe tener exactamente 10 dígitos";
    public static final String MSG_VAL_REFERENCIA = "El número de referencia debe tener exactamente 6 dígitos";
    public static final String MSG_VAL_TIPO       = "El tipo debe ser CREDITO o DEBITO";
    public static final String MSG_VAL_TOTAL      = "El total de compra debe ser mayor a 0";

    public static final String REGEX_PAN                    = "\\d{16,19}";
    public static final String REGEX_TELEFONO               = "\\d{10}";
    public static final String REGEX_REFERENCIA             = "\\d{6}";
    public static final String REGEX_TIPO_TARJETA           = "CREDITO|DEBITO";

    public static final long MINUTOS_LIMITE_ANULACION       = 5L;
}
