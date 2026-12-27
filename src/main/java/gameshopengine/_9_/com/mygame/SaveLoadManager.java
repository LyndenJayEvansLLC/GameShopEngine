/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gameshopengine._9_.com.mygame;

/**
 *
 * @author lyndenjayevansllc
 */
//package com.mygame;

import com.jme3.export.Savable;
import com.jme3.export.binary.BinaryExporter;
import com.jme3.export.binary.BinaryImporter;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;

import java.util.List;

public class SaveLoadManager {

    public static final String SAVE_ROOT_NAME = "Save";
    public static final int PAGE_SIZE = 8;

    private final File saveRoot;
    private File currentDirectory;
    private File selectedEntry;
    private int pageIndex = 0;

    public SaveLoadManager() {
        this.saveRoot = new File(SAVE_ROOT_NAME);
        this.currentDirectory = this.saveRoot;
    }

    private File ensureSaveRoot() {
        if (!saveRoot.exists()) {
            saveRoot.mkdirs();
        }
        return saveRoot;
    }

    private File createTimestampFolder() {
        ensureSaveRoot();
        String timestamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
        File folder = new File(saveRoot, timestamp);
        int counter = 1;
        while (folder.exists()) {
            folder = new File(saveRoot, timestamp + "_" + counter++);
        }
        folder.mkdirs();
        return folder;
    }

    private void writeSavable(Savable obj, File folder, int number, Class<?> clazz) {
        if (obj == null) {
            return;
        }
        String fileName = number + "." + clazz.getSimpleName() + ".GameShop";
        File outFile = new File(folder, fileName);
        try {
            BinaryExporter.getInstance().save(obj, outFile);
            System.out.println("Saved: " + outFile.getPath());
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    // --- SAVE ACTIONS ---
    public File saveCurrencySurfaces() {
        File folder = createTimestampFolder();
        int idx = 0;
        if (App.player != null && App.player.meshes != null) {
            for (CurrencyMesh cm : App.player.meshes.sequencedValues()) {
                if (cm.surfaces != null) {
                    for (CurrencySurface s : cm.surfaces) {
                        writeSavable(s, folder, idx++, CurrencySurface.class);
                    }
                }
            }
        }
        return folder;
    }

    public File saveATMS() {
        File folder = createTimestampFolder();
        int idx = 0;
        if (App.player != null) {
            if (App.player.atms != null) {
                writeSavable(App.player.atms, folder, idx++, ATMS.class);
            }
            if (App.player.meshes != null) {
                for (CurrencyMesh cm : App.player.meshes.sequencedValues()) {
                    if (cm.atms != null) {
                        writeSavable(cm.atms, folder, idx++, ATMS.class);
                    }
                    if (cm.surfaces != null) {
                        for (CurrencySurface s : cm.surfaces) {
                            if (s != null && s.atms != null) {
                                writeSavable(s.atms, folder, idx++, ATMS.class);
                            }
                        }
                    }
                }
            }
        }
        return folder;
    }

    public File saveCurrencyMeshes() {
        File folder = createTimestampFolder();
        int idx = 0;
        if (App.player != null && App.player.meshes != null) {
            for (CurrencyMesh cm : App.player.meshes.sequencedValues()) {
                writeSavable(cm, folder, idx++, CurrencyMesh.class);
            }
        }
        return folder;
    }

    public File saveGameShopPlayer() {
        File folder = createTimestampFolder();
        if (App.player != null) {
            writeSavable(App.player, folder, 0, GameShopPlayer.class);
        }
        return folder;
    }

    public File saveAll() {
        File folder = createTimestampFolder();
        int idx = 0;
        if (App.player != null) {
            writeSavable(App.player, folder, idx++, GameShopPlayer.class);
            if (App.player.atms != null) {
                writeSavable(App.player.atms, folder, idx++, ATMS.class);
            }
            if (App.player.meshes != null) {
                for (CurrencyMesh cm : App.player.meshes.sequencedValues()) {
                    writeSavable(cm, folder, idx++, CurrencyMesh.class);
                    if (cm.atms != null) {
                        writeSavable(cm.atms, folder, idx++, ATMS.class);
                    }
                    if (cm.surfaces != null) {
                        for (CurrencySurface s : cm.surfaces) {
                            writeSavable(s, folder, idx++, CurrencySurface.class);
                            if (s != null && s.atms != null) {
                                writeSavable(s.atms, folder, idx++, ATMS.class);
                            }
                        }
                    }
                }
            }
        }
        return folder;
    }

    // --- LOAD BROWSER NAVIGATION ---
    public void resetToRoot() {
        ensureSaveRoot();
        this.currentDirectory = saveRoot;
        this.selectedEntry = null;
        this.pageIndex = 0;
    }

    public File getCurrentDirectory() {
        return currentDirectory;
    }

    public File getSelectedEntry() {
        return selectedEntry;
    }

    public void setSelectedEntry(File entry) {
        this.selectedEntry = entry;
    }

    public List<File> getCurrentEntries() {
        ensureSaveRoot();
        File[] raw = currentDirectory.listFiles();
        if (raw == null || raw.length == 0) {
            return new ArrayList<>();
        }
        List<File> list = new ArrayList<>(Arrays.asList(raw));
        list.sort(Comparator.comparing(File::isFile).thenComparing(File::getName));
        return list;
    }

    public List<File> getCurrentPageEntries() {
        List<File> all = getCurrentEntries();
        int start = pageIndex * PAGE_SIZE;
        if (start >= all.size()) {
            pageIndex = 0;
            start = 0;
        }
        int end = Math.min(start + PAGE_SIZE, all.size());
        return all.subList(start, end);
    }

    public void next10() {
        List<File> all = getCurrentEntries();
        if ((pageIndex + 1) * PAGE_SIZE < all.size()) {
            pageIndex++;
        }
    }

    public void previous10() {
        if (pageIndex > 0) {
            pageIndex--;
        }
    }

    public void openSelectedFolder() {
        if (selectedEntry != null && selectedEntry.isDirectory()) {
            currentDirectory = selectedEntry;
            selectedEntry = null;
            pageIndex = 0;
        }
    }

    public void upFolder() {
        File parent = currentDirectory.getParentFile();
        if (parent != null && !currentDirectory.equals(saveRoot)) {
            currentDirectory = parent;
            selectedEntry = null;
            pageIndex = 0;
        }
    }

//    public void loadSelectedFolder() {
//        File target = (selectedEntry != null && selectedEntry.isDirectory())
//                ? selectedEntry
//                : currentDirectory;
//        if (target == null || !target.exists() || !target.isDirectory()) {
//            return;
//        }
//
//        File[] files = target.listFiles((dir, name) -> name.endsWith(".GameShop"));
//        if (files == null || files.length == 0) {
//            System.out.println("No .GameShop files found in " + target.getPath());
//            return;
//        }
//
//        Arrays.sort(files, Comparator.comparing(File::getName));
//        BinaryImporter importer = BinaryImporter.getInstance();
//        importer.setAssetManager(App.app.getAssetManager());
//
//        List<CurrencyMesh> loadedMeshes = new ArrayList<>();
//        List<CurrencySurface> loadedSurfaces = new ArrayList<>();
//        GameShopPlayer loadedPlayer = null;
//
//        for (File f : files) {
//            try {
//                Savable s = importer.load(f);
//                if (s instanceof GameShopPlayer p) {
//                    loadedPlayer = p;
//                } else if (s instanceof CurrencyMesh cm) {
//                    loadedMeshes.add(cm);
//                } else if (s instanceof CurrencySurface cs) {
//                    loadedSurfaces.add(cs);
//                } else if (s instanceof ATMS a && App.selectedSurface != null) {
//                    App.selectedSurface.atms = a;
//                    App.selectedSurface.atms.rebuildTexture();
//                }
//            } catch (IOException ex) {
//                ex.printStackTrace();
//            }
//        }
//
//        if (loadedPlayer != null) {
//            if (App.player != null && App.player.geom != null) {
//                App.app.getRootNode().detachChild(App.player.geom);
//                App.playerCollisions.remove(App.player.geom);
//            }
//            App.player = loadedPlayer;
//            App.player.bake();
//            App.player.genMarkerGeometries();
//        } else if (!loadedMeshes.isEmpty()) {
//            for (CurrencyMesh cm : loadedMeshes) {
//                App.player.addCurrencyMesh(cm);
//            }
//            App.player.bake();
//            App.player.genMarkerGeometries();
//        } else if (!loadedSurfaces.isEmpty() && App.selectedMesh != null) {
//            for (int i = 0; i < Math.min(6, loadedSurfaces.size()); i++) {
//                App.selectedMesh.surfaces[i] = loadedSurfaces.get(i);
//            }
//            App.player.bake();
//        }
//
//        System.out.println("Loaded folder: " + target.getPath());
//    }
    
    public void loadSelectedFolder() {
        File target = (selectedEntry != null && selectedEntry.isDirectory())
                ? selectedEntry
                : currentDirectory;
        if (target == null || !target.exists() || !target.isDirectory()) {
            System.out.println("Load target is not a valid folder: " + target);
            return;
        }

        File[] files = target.listFiles((dir, name) -> name.endsWith(".GameShop"));
        if (files == null || files.length == 0) {
            System.out.println("No .GameShop files found in " + target.getPath());
            return;
        }

        Arrays.sort(files, Comparator.comparing(File::getName));
        BinaryImporter importer = BinaryImporter.getInstance();
        importer.setAssetManager(App.app.getAssetManager());

        GameShopPlayer loadedPlayer = null;
        List<CurrencyMesh> loadedMeshes = new ArrayList<>();
        List<CurrencySurface> loadedSurfaces = new ArrayList<>();
        List<ATMS> loadedAtms = new ArrayList<>();

        for (File f : files) {
            try {
                Savable s = importer.load(f);
                if (s instanceof GameShopPlayer p) {
                    loadedPlayer = p;
                } else if (s instanceof CurrencyMesh cm) {
                    loadedMeshes.add(cm);
                } else if (s instanceof CurrencySurface cs) {
                    loadedSurfaces.add(cs);
                } else if (s instanceof ATMS a) {
                    a.rebuildTexture();
                    loadedAtms.add(a);
                }
            } catch (Exception ex) {
                System.err.println("Failed to load " + f.getName() + ": " + ex.getMessage());
                ex.printStackTrace();
            }
        }

        final GameShopPlayer finalPlayer = loadedPlayer;
//        App.app.enqueue(() -> {
            if (finalPlayer != null) {
                clearExistingPlayerScene();
                App.player = finalPlayer;
                finalizeLoadedPlayer();
            } else if (!loadedMeshes.isEmpty()) {
                if (App.player == null) {
                    App.player = new GameShopPlayer(loadedMeshes.toArray(new CurrencyMesh[0]), target.getName());
                } else {
                    clearExistingPlayerScene();
                    App.player.meshes.clear();
                    for (CurrencyMesh cm : loadedMeshes) {
                        App.player.addCurrencyMesh(cm);
                    }
                }
                finalizeLoadedPlayer();
            } else if (!loadedSurfaces.isEmpty() && App.selectedMesh != null) {
                for (int i = 0; i < Math.min(6, loadedSurfaces.size()); i++) {
                    CurrencySurface surf = loadedSurfaces.get(i);
                    if (surf.atms != null) {
                        surf.atms.rebuildTexture();
                    }
                    surf.initMeshBuffers();
                    App.selectedMesh.surfaces[i] = surf;
                }
                App.selectedMesh.bake(true, true);
                if (App.player != null) {
                    App.player.bake();
                }
                App.syncATMSSidePanels(App.selectedMesh);
            } else if (!loadedAtms.isEmpty() && App.selectedSurface != null) {
                App.selectedSurface.atms = loadedAtms.get(0);
                App.selectedSurface.atms.rebuildTexture();
                App.selectedSurface.bake(false);
                if (App.selectedMesh != null) {
                    App.selectedMesh.bake(true, true);
                    App.syncATMSSidePanels(App.selectedMesh);
                }
                if (App.player != null) {
                    App.player.bake();
                }
            } else {
                System.out.println("Nothing applicable to load in " + target.getPath());
                return;
            }

            Main.refreshLoadDoc();
            System.out.println("Loaded folder: " + target.getPath());
//        });
    }

    private void clearExistingPlayerScene() {
        App.deselectAllMarkerGeometries();
        if (App.player != null) {
            if (App.player.meshes != null) {
                for (CurrencyMesh cm : App.player.meshes.sequencedValues()) {
                    cm.hideMarkerGeometries();
                    if (cm.geom != null) {
                        App.app.getRootNode().detachChild(cm.geom);
                        App.meshCollisions.remove(cm.geom);
                    }
                }
            }
            if (App.player.geom != null) {
                App.app.getRootNode().detachChild(App.player.geom);
                App.playerCollisions.remove(App.player.geom);
            }
        }
        App.markerCollisions.clear();
    }

    private void finalizeLoadedPlayer() {
        if (App.player == null) {
            return;
        }
        if (App.player.atms != null) {
            App.player.atms.rebuildTexture();
        }
        if (App.player.meshes != null) {
            for (CurrencyMesh cm : App.player.meshes.sequencedValues()) {
                if (cm.atms != null) {
                    cm.atms.rebuildTexture();
                }
                if (cm.surfaces != null) {
                    for (CurrencySurface s : cm.surfaces) {
                        if (s != null) {
                            if (s.atms != null) {
                                s.atms.rebuildTexture();
                            }
                            s.initMeshBuffers();
                        }
                    }
                }
            }
        }
        App.player.bake();
        App.player.genMarkerGeometries();

        if (App.player.meshes != null && !App.player.meshes.isEmpty()) {
            CurrencyMesh first = App.player.meshes.sequencedValues().iterator().next();
            App.selectMesh(first);
            if (first.surfaces != null && first.surfaces.length > 0) {
                App.selectedSurface = first.surfaces[0];
            }
        }
    }
}
