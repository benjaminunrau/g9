import { HttpErrorResponse } from '@angular/common/http';
import { AbstractControl, FormGroup } from '@angular/forms';
import { ApiError } from './models';

export function toApiError(error: unknown): ApiError {
  if (error instanceof HttpErrorResponse) {
    if (error.status === 0) {
      return { status: 0, message: 'No se pudo conectar con el servidor. Verificá que el backend esté en ejecución.' };
    }
    const body = error.error as { message?: string; fieldErrors?: Record<string, string> } | null;
    return {
      status: error.status,
      message: friendlyMessage(error.status, body?.message),
      fieldErrors: body?.fieldErrors,
    };
  }
  return { status: -1, message: 'Ocurrió un error inesperado.' };
}

function friendlyMessage(status: number, serverMessage?: string): string {
  switch (status) {
    case 400: return 'Los datos enviados no son válidos. Revisá el formulario.';
    case 401: return 'Tu sesión no es válida o expiró. Iniciá sesión nuevamente.';
    case 403: return 'No tenés permiso para realizar esta acción.';
    case 404: return 'El recurso solicitado no existe.';
    case 409: return 'La operación no se puede completar porque el registro tiene datos relacionados.';
    default: return serverMessage ?? 'Error del servidor. Intentá nuevamente.';
  }
}

/**
 * Shows backend field errors next to the matching form controls.
 * Returns messages that belong to no control (e.g. class-level rules) so the form can display them.
 */
export function applyFieldErrors(form: FormGroup, error: ApiError): string[] {
  const unmatched: string[] = [];
  for (const [field, message] of Object.entries(error.fieldErrors ?? {})) {
    const control: AbstractControl | null = form.get(field);
    if (control) {
      control.setErrors({ server: message });
      control.markAsTouched();
    } else {
      unmatched.push(message);
    }
  }
  return unmatched;
}
