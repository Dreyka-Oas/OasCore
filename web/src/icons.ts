import { IconAdjustments, IconAlertTriangle, IconCode, IconFileText, IconHistory, IconHome, IconTable, IconTerminal2, IconUsers } from '@tabler/icons-react';

/** Tabler icons that pages and cards call by name: add the ones the mod needs, remove the others. */
export const icons = {
  Adjustments: IconAdjustments,
  AlertTriangle: IconAlertTriangle,
  Code: IconCode,
  FileText: IconFileText,
  History: IconHistory,
  Home: IconHome,
  Table: IconTable,
  Terminal2: IconTerminal2,
  Users: IconUsers,
};
export type IconName = keyof typeof icons;
