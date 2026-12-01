export interface ApiError {
  status: number;
  error?: string;
  message: string;
  timestamp?: string;
  fieldErrors?: Record<string, string>;
}

/**
 * Extrae un mensaje legible de un HttpErrorResponse del backend (incluyendo fieldErrors en 400).
 * Retorna null en errores ya gestionados globalmente por errorInterceptor (0, 403, >=500)
 * para no sobrescribir su banner.
 */
export function extraerErrorApi(err: any, fallback: string): string | null {
  const status = err?.status;
  if (status === 0 || status === 403 || (typeof status === 'number' && status >= 500)) {
    return null;
  }
  const fe = err?.error?.fieldErrors;
  if (fe && typeof fe === 'object') {
    const msgs = Object.values(fe).filter((v) => typeof v === 'string' && v.trim().length > 0);
    if (msgs.length > 0) {
      return msgs.join(' · ');
    }
  }
  if (typeof err?.error?.message === 'string' && err.error.message.trim().length > 0) {
    return err.error.message;
  }
  return fallback;
}
