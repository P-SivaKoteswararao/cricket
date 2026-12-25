import { CheckCircle2, AlertTriangle, Info, X } from 'lucide-react';
import { useToast } from '../../context/ToastContext';

export default function ToastContainer() {
  const { toasts, dismissToast } = useToast();
  if (!toasts.length) return null;

  const styles = {
    success: { bg: '#00A86B', icon: CheckCircle2 },
    error: { bg: '#DC2626', icon: AlertTriangle },
    warning: { bg: '#D97706', icon: AlertTriangle },
    info: { bg: '#101B35', icon: Info },
  };

  return (
    <div
      className="position-fixed bottom-0 end-0 p-3 d-flex flex-column gap-2"
      style={{ zIndex: 1090, maxWidth: 380 }}
      aria-live="polite"
    >
      {toasts.map((t) => {
        const s = styles[t.variant] || styles.info;
        const Icon = s.icon;
        return (
          <div
            key={t.id}
            className="text-white rounded-3 shadow-lg px-3 py-2 d-flex align-items-start gap-2"
            style={{ backgroundColor: s.bg }}
            role="alert"
          >
            <Icon size={18} className="mt-1 flex-shrink-0" />
            <div className="small flex-grow-1">{t.message}</div>
            <button
              type="button"
              onClick={() => dismissToast(t.id)}
              className="btn btn-sm p-0 text-white opacity-75 border-0"
              aria-label="Dismiss notification"
            >
              <X size={16} />
            </button>
          </div>
        );
      })}
    </div>
  );
}
