package clinica.ui;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.Color;
import java.util.Map;

/**
 * Tema visual do sistema, seguindo convenções de interfaces para saúde:
 * paleta verde-azulada (calma e associada a cuidado), contraste mínimo WCAG AA (4,5:1)
 * para texto, alvos de clique amplos e cor sempre acompanhada de texto.
 */
public final class Tema {

    // Paleta
    public static final Color PRIMARIA = new Color(0x0F766E);        // teal 700 (branco sobre ela: 5,5:1)
    public static final Color PRIMARIA_ESCURA = new Color(0x115E59);
    public static final Color PRIMARIA_CLARA = new Color(0xCCFBF1);  // seleção em tabelas
    public static final Color LATERAL = new Color(0xEAF5F3);         // menu lateral claro
    public static final Color LATERAL_HOVER = new Color(0xD3EBE7);
    public static final Color TEXTO = new Color(0x1F2937);
    public static final Color TEXTO_SUAVE = new Color(0x4B5563);     // 7:1 sobre branco
    public static final Color BORDA = new Color(0xD1E7E3);
    public static final Color PERIGO = new Color(0xB91C1C);

    // Cores de status (sempre usadas junto com um texto)
    public static final Color STATUS_HOJE = new Color(0xB45309);
    public static final Color STATUS_AGENDADA = PRIMARIA;
    public static final Color STATUS_REALIZADA = new Color(0x6B7280);

    private Tema() {
    }

    /** Instala o tema (FlatLaf + cores de destaque). Chamar antes de criar qualquer componente. */
    public static void aplicar() {
        FlatLightLaf.setGlobalExtraDefaults(Map.of(
                "@accentColor", "#0F766E",
                "@background", "#FFFFFF"));
        FlatLightLaf.setup();
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 8);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("defaultFont", new java.awt.Font(java.awt.Font.SANS_SERIF, java.awt.Font.PLAIN, 14));
        UIManager.put("ToolTip.background", new Color(0x134E4A));
        UIManager.put("ToolTip.foreground", Color.WHITE);
    }
}
