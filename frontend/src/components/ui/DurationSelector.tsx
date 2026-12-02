const DURATION_OPTIONS = [1, 2, 3, 4, 5, 6] as const;

interface DurationSelectorProps {
  value: number;
  onChange: (hours: number) => void;
  label?: string;
}

export function DurationSelector({
  value,
  onChange,
  label = "Charging Duration",
}: DurationSelectorProps) {
  return (
    <div>
      <span className="field-label">{label}</span>
      <div className="grid grid-cols-6 segmented-group">
        {DURATION_OPTIONS.map((option) => (
          <button
            key={option}
            type="button"
            onClick={() => onChange(option)}
            className={`py-2 text-sm font-medium ${
              value === option ? "segmented-btn-active" : "segmented-btn"
            }`}
          >
            {option}h
          </button>
        ))}
      </div>
    </div>
  );
}
