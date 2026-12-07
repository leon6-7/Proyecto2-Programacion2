package proyecto.pantallas;

import proyecto.JuegoApp;
import proyecto.ui.Formulario;
import proyecto.modelo.DatosUser.*;
import proyecto.Persistencia.SeguridadContrasena;
import proyecto.servicios.ValidarContrasena;
import java.text.SimpleDateFormat;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.utils.*;
import javax.swing.JFileChooser;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import com.badlogic.gdx.Gdx;

public class PantallaConfiguracion extends Formulario {
    public PantallaConfiguracion(JuegoApp app) {
        super(app);
        titulo(t("Configuracion", "Settings"));
        boton(t("Datos personales", "Personal data"), () -> app.abrir(datos()));
        boton("Avatar", () -> app.abrir(avatares()));
        boton("Audio", () -> app.abrir(audio()));
        boton("Espanol / English", () -> {
            Preferencias p = app.getSesion().getPreferencias();
            p.setIdioma(app.ingles() ? "es" : "en");
            try {
                app.guardar();
                app.regresar();
            } catch (Exception e) {
                error(e);
            }
        });
        boton(t("Regresar", "Back"), app::regresar);
        pie();
    }

    private Formulario datos() {
        return new Formulario(app) {
            {
                Usuario u = app.getSesion().getUsuario();

                SimpleDateFormat fecha =
                    new SimpleDateFormat("dd/MM/yyyy");

                SimpleDateFormat fechaHora =
                    new SimpleDateFormat("dd/MM/yyyy HH:mm");

                titulo(t("Datos personales", "Personal data"));

                Table informacion = new Table();

                informacion.pad(12);

                Label encabezado = new Label(
                    t("Informacion de la cuenta",
                        "Account information"), skin);

                encabezado.setColor(Color.WHITE);

                informacion.add(encabezado)
                    .colspan(2).left().padBottom(10).row();

                informacion.add(new Label(
                        t("Usuario:", "Username:"), skin))
                    .left().expandX().pad(5);

                informacion.add(new Label(u.getUsuario(), skin))
                    .right().pad(5).row();

                informacion.add(new Label(
                    t("Fecha de registro:", "Registration date:"),
                    skin)).left().pad(5);

                informacion.add(new Label(
                    fecha.format(u.getRegistro().getTime()),
                    skin)).right().pad(5).row();

                informacion.add(new Label(
                    t("Ultimo inicio de sesion:", "Last login:"),
                    skin)).left().pad(5);

                informacion.add(new Label(
                    fechaHora.format(u.getUltimaSesion().getTime()),
                    skin)).right().pad(5).row();

                tabla.add(informacion)
                    .width(520).padBottom(12).row();

                Table perfil = new Table();

                perfil.pad(12);

                Label editar = new Label(
                    t("Editar perfil", "Edit profile"), skin);

                editar.setColor(Color.WHITE);

                perfil.add(editar).left().padBottom(8).row();

                perfil.add(new Label(
                        t("Nombre completo", "Full name"), skin))
                    .left().row();

                TextField n = new TextField(u.getNombre(), skin);

                perfil.add(n).width(480).height(32).padBottom(10).row();

                Label cambiarClave = new Label(
                    t("Cambiar contrasena", "Change password"),
                    skin);

                cambiarClave.setColor(Color.WHITE);

                perfil.add(cambiarClave).left().padBottom(5).row();

                Label aviso = new Label(
                    t("Deja las claves vacias para conservar tu contrasena.",
                        "Leave passwords empty to keep your current password."),
                    skin);

                aviso.setColor(Color.WHITE);

                perfil.add(aviso).left().padBottom(8).row();

                perfil.add(new Label(
                    t("Contrasena actual", "Current password"),
                    skin)).left().row();

                TextField a = new TextField("", skin);

                a.setPasswordMode(true);
                a.setPasswordCharacter('*');

                perfil.add(a).width(480).height(32).padBottom(6).row();

                perfil.add(new Label(
                    t("Nueva contrasena", "New password"),
                    skin)).left().row();

                TextField b = new TextField("", skin);

                b.setPasswordMode(true);
                b.setPasswordCharacter('*');

                perfil.add(b).width(480).height(32).padBottom(8).row();

                TextButton visibilidad = new TextButton(
                    t("Mostrar contrasenas", "Show passwords"),
                    skin);

                visibilidad.addListener(new ChangeListener() {
                    @Override
                    public void changed(ChangeEvent e, Actor actor) {

                        boolean mostrar = a.isPasswordMode();

                        a.setPasswordMode(!mostrar);
                        b.setPasswordMode(!mostrar);

                        visibilidad.setText(mostrar
                            ? t("Ocultar contrasenas", "Hide passwords")
                            : t("Mostrar contrasenas", "Show passwords"));

                        app.clic();
                    }
                });

                perfil.add(visibilidad)
                    .width(230).height(32).right().row();

                tabla.add(perfil).width(520).row();

                Table acciones = new Table();

                TextButton guardar = new TextButton(
                    t("Guardar cambios", "Save changes"), skin);

                TextButton regresar = new TextButton(
                    t("Regresar", "Back"), skin);

                guardar.addListener(new ChangeListener() {
                    @Override
                    public void changed(ChangeEvent e, Actor actor) {

                        Gdx.app.postRunnable(() -> {
                            try {
                                app.clic();

                                if (n.getText().trim().isEmpty()) {
                                    throw new Exception(
                                        t("Nombre vacio", "Empty name"));
                                }

                                if (!a.getText().isEmpty()
                                    || !b.getText().isEmpty()) {

                                    if (a.getText().isEmpty()
                                        || b.getText().isEmpty()) {

                                        throw new Exception(t(
                                            "Completa ambas contrasenas",
                                            "Complete both passwords"));
                                    }

                                    if (!SeguridadContrasena.verificar(
                                        a.getText(), u.getHash())) {

                                        throw new Exception(t(
                                            "Contrasena actual incorrecta",
                                            "Incorrect current password"));
                                    }

                                    if (!ValidarContrasena.valida(b.getText())) {

                                        throw new Exception(t(
                                            "La nueva contrasena es debil",
                                            "The new password is too weak"));
                                    }

                                    u.setHash(SeguridadContrasena.generar(
                                        b.getText()));
                                }

                                u.setNombre(n.getText().trim());

                                app.guardar();
                                app.regresar();

                            } catch (Exception ex) {
                                error(ex);
                            }
                        });
                    }
                });

                regresar.addListener(new ChangeListener() {
                    @Override
                    public void changed(ChangeEvent e, Actor actor) {
                        Gdx.app.postRunnable(() -> {
                            app.clic();
                            app.regresar();
                        });
                    }
                });

                acciones.add(guardar).size(255, 36).pad(5);
                acciones.add(regresar).size(255, 36).pad(5);

                tabla.add(acciones).row();

                pie();
            }
        };
    }

    private Formulario avatares() {
        return new Formulario(app) {
            {
                titulo("Avatar");
                Table galeria = new Table();
                Image previa = new Image();
                final String[] elegido = {app.getSesion().getUsuario().getAvatar()};
                app.getRecursos().cargarAvatar(elegido[0]);
                previa.setDrawable(
                        new TextureRegionDrawable(
                                new com.badlogic.gdx.graphics.g2d.TextureRegion(
                                        app.getRecursos().avatar(elegido[0]))));
                for (int i = 1; i <= 7; i++) {
                    String ruta = "avatares/avatar" + i + ".png";
                    app.getRecursos().cargarAvatar(ruta);
                    ImageButton b = new ImageButton(
                            new TextureRegionDrawable(
                                    new com.badlogic.gdx.graphics.g2d.TextureRegion(
                                            app.getRecursos().avatar(ruta))));
                    b.addListener(new ChangeListener() {
                        public void changed(ChangeEvent e, Actor a) {
                            elegido[0] = ruta;
                            previa.setDrawable(
                                    new TextureRegionDrawable(
                                            new com.badlogic.gdx.graphics.g2d.TextureRegion(
                                                    app.getRecursos().avatar(ruta))));
                        }
                    });
                    galeria.add(b).size(65);
                }
                tabla.add(galeria).row();
                tabla.add(previa).size(100).row();
                boton(t("Confirmar", "Confirm"), () -> {
                    try {
                        app.getSesion().getUsuario().setAvatar(elegido[0]);
                        app.guardar();
                        app.regresar();
                    } catch (Exception e) {
                        error(e);
                    }
                });
                boton(t("Subir imagen", "Upload image"), () -> {

                    SwingUtilities.invokeLater(() -> {

                        JFileChooser selector = new JFileChooser();

                        selector.setFileFilter(new FileNameExtensionFilter(
                            "Imagenes PNG y JPG", "png", "jpg", "jpeg"));

                        selector.setAcceptAllFileFilterUsed(false);

                        if (selector.showOpenDialog(null)
                            == JFileChooser.APPROVE_OPTION) {

                            File archivo = selector.getSelectedFile();

                            Gdx.app.postRunnable(() -> {
                                try {
                                    String ruta = "avatares/personalizado_"
                                        + app.getSesion().getUsuario().getUsuario()
                                        + "_" + System.currentTimeMillis()
                                        + "_" + archivo.getName();

                                    Gdx.files.local(ruta).parent().mkdirs();

                                    Gdx.files.absolute(archivo.getAbsolutePath())
                                        .copyTo(Gdx.files.local(ruta));

                                    app.getRecursos().cargarAvatar(ruta);

                                    app.getSesion().getUsuario().setAvatar(ruta);

                                    app.guardar();
                                    app.regresar();

                                } catch (Exception e) {
                                    error(e);
                                }
                            });
                        }
                    });
                });
                boton(t("Regresar", "Back"), app::regresar);

                pie();
            }
        };
    }

    private Formulario audio() {
        return new Formulario(app) {
            {
                Preferencias p = app.getSesion().getPreferencias();
                titulo("Audio");
                Table pistas = new Table();
                for (int i = 0; i < 6; i++) {
                    String r = i == 0 ? "musica/menu.mp3"
                        : "musica/menu" + i + ".mp3";
                    TextButton pista = new TextButton(t("Pista ", "Track ") + i, skin);
                    pista.addListener(new ChangeListener() {
                        public void changed(ChangeEvent e, Actor a) {
                            p.setPista(r);
                            app.getAudio().pista(r);
                        }
                    });
                    pistas.add(pista).size(105, 35).pad(3);
                    if (i % 3 == 2)
                        pistas.row();
                }
                tabla.add(pistas).row();
                TextField m = campo(t("Volumen musica 0-100", "Music volume 0-100"), false),
                        s = campo(t("Volumen efectos 0-100", "Effects volume 0-100"), false);
                m.setText("" + (int) (p.getVolumenMusica() * 100));
                s.setText("" + (int) (p.getVolumenEfectos() * 100));
                boton("Mute", () -> p.setMute(!p.isMute()));
                boton(t("Musica on/off", "Music on/off"), () -> p.setMusicaActiva(!p.isMusicaActiva()));
                boton(t("Guardar", "Save"), () -> {
                    try {
                        p.setVolumenMusica(Float.parseFloat(m.getText()) / 100);
                        p.setVolumenEfectos(Float.parseFloat(s.getText()) / 100);
                        app.guardar();
                        app.regresar();
                    } catch (Exception e) {
                        error(e);
                    }
                });
                pie();
            }
        };
    }
}
