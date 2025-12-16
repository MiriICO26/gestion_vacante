# main.py o donde tengas tu lógica
from services.notifications import enviar_correo

def procesar_solicitud(usuario, aceptada):
    if aceptada:
        enviar_correo(usuario.email, "Aceptación", "<strong>Felicidades, aceptado!</strong>")
    else:
        enviar_correo(usuario.email, "Rechazo", "<strong>Lo sentimos, rechazado.</strong>")
