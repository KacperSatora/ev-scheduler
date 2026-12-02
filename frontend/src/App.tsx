import { useEffect, useRef, useState } from "react";
import { EnergyMixSection } from "./components/energy/EnergyMixSection";
import { OptimalWindowPanel } from "./components/energy/OptimalWindowPanel";
import { Header } from "./components/layout/Header";
import { ReservationsSection } from "./components/reservations/ReservationsSection";
import {
  getNextWholeHourUtcInput,
  toUtcDateTimeInput,
} from "./utils/formatters";

function App() {
  const [darkMode, setDarkMode] = useState(false);
  const [startTimeInput, setStartTimeInput] = useState(
    getNextWholeHourUtcInput,
  );
  const [durationHours, setDurationHours] = useState(2);
  const reservationsRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    document.documentElement.classList.toggle("dark", darkMode);
  }, [darkMode]);

  const handleScheduleWindow = (startTime: string, hours: number) => {
    setStartTimeInput(toUtcDateTimeInput(startTime));
    setDurationHours(hours);
    reservationsRef.current?.scrollIntoView({
      behavior: "smooth",
      block: "start",
    });
  };

  return (
    <div className="min-h-screen flex flex-col">
      <Header
        darkMode={darkMode}
        onToggleDarkMode={() => setDarkMode((prev) => !prev)}
      />

      <main className="flex-1 max-w-7xl w-full mx-auto px-4 sm:px-6 py-6 space-y-6">
        <div className="grid gap-6 lg:grid-cols-12 items-start">
          <div className="lg:col-span-7">
            <EnergyMixSection />
          </div>
          <div className="lg:col-span-5">
            <OptimalWindowPanel onScheduleWindow={handleScheduleWindow} />
          </div>
        </div>

        <div ref={reservationsRef}>
          <ReservationsSection
            startTimeInput={startTimeInput}
            onStartTimeChange={setStartTimeInput}
            durationHours={durationHours}
            onDurationChange={setDurationHours}
          />
        </div>
      </main>
    </div>
  );
}

export default App;
