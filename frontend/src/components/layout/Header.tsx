import { Moon, Sun, Zap } from "lucide-react";

interface HeaderProps {
  darkMode: boolean;
  onToggleDarkMode: () => void;
}

export function Header({ darkMode, onToggleDarkMode }: HeaderProps) {
  return (
    <header className="bg-neutral-900 text-neutral-100 border-b border-neutral-700">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 h-12 flex items-center justify-between">
        <div className="flex items-center gap-2.5">
          <Zap className="w-4 h-4 text-green-400" />
          <span className="text-sm font-semibold tracking-tight">
            GridCharge <span className="font-normal text-neutral-300">UK</span>
          </span>
          <span className="hidden sm:inline-block text-xs text-neutral-400 border-l border-neutral-700 pl-2.5 ml-1">
            Smart EV Charging
          </span>
        </div>

        <button
          type="button"
          onClick={onToggleDarkMode}
          aria-label="Toggle color theme"
          className="h-12 px-3 flex items-center gap-2 text-xs text-neutral-300 hover:bg-neutral-800 hover:text-white transition-colors cursor-pointer"
        >
          {darkMode ? <Sun className="w-4 h-4" /> : <Moon className="w-4 h-4" />}
          <span className="hidden sm:inline">
            {darkMode ? "Light" : "Dark"}
          </span>
        </button>
      </div>
    </header>
  );
}
