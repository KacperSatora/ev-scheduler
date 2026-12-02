import { AlertCircle, CheckCircle2, Info } from "lucide-react";

interface StatusBannerProps {
  variant: "error" | "success" | "info";
  message: string;
}

const STYLES = {
  error:
    "border-l-red-600 bg-red-50 text-red-900 dark:bg-red-950/60 dark:text-red-200",
  success:
    "border-l-brand bg-green-50 text-green-900 dark:bg-green-950/60 dark:text-green-200",
  info: "border-l-blue-600 bg-blue-50 text-blue-900 dark:bg-blue-950/60 dark:text-blue-200",
};

const ICONS = {
  error: AlertCircle,
  success: CheckCircle2,
  info: Info,
};

export function StatusBanner({ variant, message }: StatusBannerProps) {
  const Icon = ICONS[variant];

  return (
    <div
      role="alert"
      className={`flex items-start gap-3 p-3 rounded-md border border-line border-l-4 text-sm ${STYLES[variant]}`}
    >
      <Icon className="w-4 h-4 shrink-0 mt-0.5" />
      <span>{message}</span>
    </div>
  );
}
