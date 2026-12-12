import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JButton;

/**
 * Yuvarlatılmış köşeli, hover / pressed durumlarını çizen özel buton.
 * DOLU: birincil renkli buton, IKINCIL: sade kartı tonlu buton,
 * SEGMENT: segmented control içindeki seçilebilir parça.
 */
public class ModernButon extends JButton {
    public enum Stil { DOLU, IKINCIL, SEGMENT }

    private Color renk;
    private final Stil stil;
    private boolean secili;
    private int yaricap = 14;

    public ModernButon(String metin, Color renk, Stil stil) {
        super(metin);
        this.renk = renk;
        this.stil = stil;
        setFont(Tema.font(Font.BOLD, 14));
        setForeground(Tema.YAZI);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setFocusable(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
    }

    public void setRenk(Color renk) {
        this.renk = renk;
        repaint();
    }

    public void setSecili(boolean secili) {
        this.secili = secili;
        repaint();
    }

    public boolean isSecili() {
        return secili;
    }

    public void setYaricap(int yaricap) {
        this.yaricap = yaricap;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.kaliteliCizim(g2);

        ButtonModel model = getModel();
        boolean aktif = isEnabled();
        boolean hover = aktif && model.isRollover();
        boolean basili = aktif && model.isArmed() && model.isPressed();
        int w = getWidth();
        int h = getHeight();

        if (!aktif) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.38f));
        }

        Color dolgu = null;
        Color kenar = null;
        Color yazi = Tema.YAZI;

        switch (stil) {
            case DOLU:
                dolgu = basili ? Tema.karistir(renk, Color.BLACK, 0.2)
                      : hover ? Tema.karistir(renk, Color.WHITE, 0.14) : renk;
                yazi = Tema.acikMi(dolgu) ? Tema.ARKA : Color.WHITE;
                break;
            case IKINCIL:
                if (secili) {
                    // Aç/Kapa butonları için "açık" görünümü: renkli ton + renkli kenar
                    dolgu = Tema.karistir(Tema.KART, renk, basili ? 0.15 : hover ? 0.32 : 0.24);
                    kenar = renk;
                } else {
                    dolgu = basili ? Tema.KART_KOYU : hover ? Tema.KENAR : Tema.KART;
                    kenar = hover ? Tema.KENAR_ACIK : Tema.KENAR;
                }
                break;
            case SEGMENT:
            default:
                if (secili) {
                    dolgu = basili ? Tema.karistir(renk, Color.BLACK, 0.2) : renk;
                    yazi = Tema.acikMi(dolgu) ? Tema.ARKA : Color.WHITE;
                } else {
                    dolgu = basili ? Tema.alfa(Color.WHITE, 22) : hover ? Tema.alfa(Color.WHITE, 12) : null;
                    yazi = hover ? Tema.YAZI : Tema.YAZI_IKINCIL;
                }
                break;
        }

        if (dolgu != null) {
            if (stil != Stil.IKINCIL && (secili || stil == Stil.DOLU) && aktif && !basili) {
                // Hafif renkli parlama (glow)
                g2.setColor(Tema.alfa(renk, hover ? 70 : 45));
                g2.fillRoundRect(0, 2, w, h - 2, yaricap + 2, yaricap + 2);
            }
            g2.setColor(dolgu);
            g2.fillRoundRect(0, 0, w - 1, h - 2, yaricap, yaricap);
            if (stil == Stil.DOLU || secili) {
                // Üst ince parlak vurgu
                g2.setColor(Tema.alfa(Color.WHITE, hover ? 45 : 28));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, w - 2, h - 3, yaricap, yaricap);
            }
        }
        if (kenar != null) {
            g2.setColor(kenar);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, w - 2, h - 3, yaricap, yaricap);
        }

        String metin = getText();
        if (metin != null && !metin.isEmpty()) {
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int tx = (w - fm.stringWidth(metin)) / 2;
            int ty = (h - 2 - fm.getHeight()) / 2 + fm.getAscent() + (basili ? 1 : 0);
            g2.setColor(yazi);
            g2.drawString(metin, tx, ty);
        }
        g2.dispose();
    }
}
