import { create } from 'zustand';

interface PropertiesState {
  editingNodeId: string | null;
  openProperties: (nodeId: string) => void;
  closeProperties: () => void;
}

export const usePropertiesStore = create<PropertiesState>((set) => ({
  editingNodeId: null,
  openProperties: (nodeId) => set({ editingNodeId: nodeId }),
  closeProperties: () => set({ editingNodeId: null }),
}));
