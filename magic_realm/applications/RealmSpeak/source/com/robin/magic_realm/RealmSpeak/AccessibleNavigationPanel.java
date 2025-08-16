package com.robin.magic_realm.RealmSpeak;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

import javax.swing.*;
import javax.swing.border.TitledBorder;

import com.robin.magic_realm.components.ClearingDetail;
import com.robin.magic_realm.components.TileComponent;
import com.robin.magic_realm.components.RealmComponent;
import com.robin.magic_realm.components.StateChitComponent;
import com.robin.magic_realm.components.PathDetail;
import com.robin.magic_realm.components.attribute.TileLocation;
import com.robin.magic_realm.components.attribute.ColorMagic;
import com.robin.magic_realm.components.swing.CenteredMapView;
import com.robin.magic_realm.components.utility.Constants;
import com.robin.magic_realm.components.utility.ICharacterFrame;
import com.robin.magic_realm.components.wrapper.CharacterWrapper;

/**
 * Accessible navigation panel for blind players.
 * Provides text-based navigation and map information.
 */
public class AccessibleNavigationPanel extends JPanel {
	
	private CharacterWrapper character;
	private RealmGameHandler gameHandler;
	private CenteredMapView mapView;
	
	// Current location display
	private JLabel currentLocationLabel;
	private JTextArea currentContentsArea;
	
	// Movement options
	private JList<ClearingOption> availableMovesListControl;
	private JList<ClearingOption> possibleMovesListControl;
	private DefaultListModel<ClearingOption> availableMovesModel;
	private DefaultListModel<ClearingOption> possibleMovesModel;
	
	// Local area display
	private JTextArea adjacentTilesArea;
	private JTextArea currentTileDetailsArea;
	
	// Map browser
	private JComboBox<TileOption> tileSelector;
	private DefaultComboBoxModel<TileOption> tileSelectorModel;
	private JTextArea selectedTileInfoArea;
	
	// Action buttons
	private JButton moveToSelectedButton;
	private JButton cancelMovementButton;
	private JButton refreshButton;
	
	public AccessibleNavigationPanel(CharacterWrapper character, RealmGameHandler gameHandler) {
		this.character = character;
		this.gameHandler = gameHandler;
		this.mapView = gameHandler.getInspector().getMap();
		
		initComponents();
		updateDisplay();
	}
	
	private void initComponents() {
		setLayout(new BorderLayout());
		
		// Create tabbed pane for different views
		JTabbedPane tabs = new JTabbedPane();
		
		// Tab 1: Current Location & Movement
		tabs.addTab("Movement", createMovementPanel());
		
		// Tab 2: Local Area Map
		tabs.addTab("Local Area", createLocalAreaPanel());
		
		// Tab 3: Map Browser
		tabs.addTab("Map Browser", createMapBrowserPanel());
		
		add(tabs, BorderLayout.CENTER);
	}
	
	private JPanel createMovementPanel() {
		JPanel panel = new JPanel(new BorderLayout());
		
		// Current location info
		JPanel locationPanel = new JPanel(new BorderLayout());
		locationPanel.setBorder(new TitledBorder("Current Location"));
		
		currentLocationLabel = new JLabel();
		currentLocationLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
		locationPanel.add(currentLocationLabel, BorderLayout.NORTH);
		
		currentContentsArea = new JTextArea(3, 40);
		currentContentsArea.setEditable(false);
		currentContentsArea.setBackground(getBackground());
		locationPanel.add(new JScrollPane(currentContentsArea), BorderLayout.CENTER);
		
		panel.add(locationPanel, BorderLayout.NORTH);
		
		// Movement options
		JPanel movementPanel = new JPanel(new GridLayout(1, 2, 5, 0));
		
		// Available moves (normal movement)
		JPanel availablePanel = new JPanel(new BorderLayout());
		availablePanel.setBorder(new TitledBorder("Available Moves"));
		
		availableMovesModel = new DefaultListModel<>();
		availableMovesListControl = new JList<>(availableMovesModel);
		availableMovesListControl.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		availablePanel.add(new JScrollPane(availableMovesListControl), BorderLayout.CENTER);
		
		movementPanel.add(availablePanel);
		
		// Possible moves (requires fatigue)
		JPanel possiblePanel = new JPanel(new BorderLayout());
		possiblePanel.setBorder(new TitledBorder("Possible Moves (Fatigue Required)"));
		
		possibleMovesModel = new DefaultListModel<>();
		possibleMovesListControl = new JList<>(possibleMovesModel);
		possibleMovesListControl.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		possiblePanel.add(new JScrollPane(possibleMovesListControl), BorderLayout.CENTER);
		
		movementPanel.add(possiblePanel);
		
		panel.add(movementPanel, BorderLayout.CENTER);
		
		// Action buttons
		JPanel buttonPanel = new JPanel(new FlowLayout());
		
		moveToSelectedButton = new JButton("Move to Selected Location");
		moveToSelectedButton.addActionListener(e -> performMove());
		buttonPanel.add(moveToSelectedButton);
		
		cancelMovementButton = new JButton("Cancel Movement");
		cancelMovementButton.addActionListener(e -> cancelMovement());
		buttonPanel.add(cancelMovementButton);
		
		refreshButton = new JButton("Refresh");
		refreshButton.addActionListener(e -> updateDisplay());
		buttonPanel.add(refreshButton);
		
		panel.add(buttonPanel, BorderLayout.SOUTH);
		
		return panel;
	}
	
	private JPanel createLocalAreaPanel() {
		JPanel panel = new JPanel(new BorderLayout());
		
		// Current tile details
		JPanel tilePanel = new JPanel(new BorderLayout());
		tilePanel.setBorder(new TitledBorder("Current Tile Details"));
		
		currentTileDetailsArea = new JTextArea(8, 40);
		currentTileDetailsArea.setEditable(false);
		currentTileDetailsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
		tilePanel.add(new JScrollPane(currentTileDetailsArea), BorderLayout.CENTER);
		
		panel.add(tilePanel, BorderLayout.CENTER);
		
		// Adjacent tiles
		JPanel adjacentPanel = new JPanel(new BorderLayout());
		adjacentPanel.setBorder(new TitledBorder("Adjacent Tiles"));
		
		adjacentTilesArea = new JTextArea(6, 40);
		adjacentTilesArea.setEditable(false);
		adjacentTilesArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
		adjacentPanel.add(new JScrollPane(adjacentTilesArea), BorderLayout.CENTER);
		
		panel.add(adjacentPanel, BorderLayout.SOUTH);
		
		return panel;
	}
	
	private JPanel createMapBrowserPanel() {
		JPanel panel = new JPanel(new BorderLayout());
		
		// Tile selector
		JPanel selectorPanel = new JPanel(new BorderLayout());
		selectorPanel.setBorder(new TitledBorder("Browse Tiles"));
		
		tileSelectorModel = new DefaultComboBoxModel<>();
		tileSelector = new JComboBox<>(tileSelectorModel);
		tileSelector.addActionListener(e -> updateSelectedTileInfo());
		selectorPanel.add(tileSelector, BorderLayout.NORTH);
		
		selectedTileInfoArea = new JTextArea(15, 50);
		selectedTileInfoArea.setEditable(false);
		selectedTileInfoArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
		selectorPanel.add(new JScrollPane(selectedTileInfoArea), BorderLayout.CENTER);
		
		panel.add(selectorPanel, BorderLayout.CENTER);
		
		return panel;
	}
	
	public void updateDisplay() {
		updateCurrentLocation();
		updateMovementOptions();
		updateLocalAreaInfo();
		updateMapBrowser();
	}
	
	private void updateCurrentLocation() {
		TileLocation currentLoc = character.getCurrentLocation();
		if (currentLoc != null && currentLoc.tile != null) {
			String locationText = currentLoc.tile.getTileName();
			if (currentLoc.clearing != null) {
				locationText += " clearing " + currentLoc.clearing.getNum();
				locationText += " (" + currentLoc.clearing.getType() + ")";
			}
			currentLocationLabel.setText(locationText);
			
			// Show what's in the current location (only what this character can see)
			StringBuilder contents = new StringBuilder();
			if (currentLoc.clearing != null) {
				StringBuilder locationInfo = new StringBuilder();
				
				// Check for dwelling
				RealmComponent dwelling = currentLoc.clearing.getDwelling();
				System.out.println("DEBUG: Current location checking dwelling for clearing " + currentLoc.clearing.getNum() + ", found: " + (dwelling != null ? dwelling.getGameObject().getName() : "null"));
				if (dwelling != null) {
					if (locationInfo.length() > 0) locationInfo.append(", ");
					locationInfo.append(dwelling.getGameObject().getName());
				}
				
				// Check for guild
				RealmComponent guild = currentLoc.clearing.getGuild();
				if (guild != null) {
					if (locationInfo.length() > 0) locationInfo.append(", ");
					locationInfo.append(guild.getGameObject().getName());
				}
				
				// Check for red specials
				ArrayList<RealmComponent> redSpecials = currentLoc.clearing.getRedSpecials();
				for (RealmComponent rs : redSpecials) {
					if (locationInfo.length() > 0) locationInfo.append(", ");
					locationInfo.append(rs.getGameObject().getName());
				}
				
				// Show visible components
				Collection<RealmComponent> components = currentLoc.clearing.getClearingComponentsInPlainSight(character);
				for (RealmComponent rc : components) {
					if (locationInfo.length() > 0) locationInfo.append(", ");
					locationInfo.append(rc.getGameObject().getName());
				}
				
				if (locationInfo.length() > 0) {
					contents.append("Present: ").append(locationInfo.toString());
				} else {
					contents.append("Nothing present");
				}
			}
			currentContentsArea.setText(contents.toString());
		}
	}
	
	private void updateMovementOptions() {
		// Clear existing options
		availableMovesModel.clear();
		possibleMovesModel.clear();
		
		if (character != null) {
			// Get available moves (no fatigue required)
			ArrayList<ClearingDetail> availableMoves = character.findAvailableClearingMoves();
			for (ClearingDetail clearing : availableMoves) {
				availableMovesModel.addElement(new ClearingOption(clearing, false, character));
			}
			
			// Get possible moves (fatigue required)
			ArrayList<ClearingDetail> possibleMoves = character.findPossibleClearingMoves();
			for (ClearingDetail clearing : possibleMoves) {
				// Only add if not already in available moves
				if (!availableMoves.contains(clearing)) {
					possibleMovesModel.addElement(new ClearingOption(clearing, true, character));
				}
			}
		}
	}
	
	private void updateLocalAreaInfo() {
		TileLocation currentLoc = character.getCurrentLocation();
		if (currentLoc == null || currentLoc.tile == null) return;
		
		TileComponent currentTile = currentLoc.tile;
		
		// Current tile details
		StringBuilder tileInfo = new StringBuilder();
		tileInfo.append("Tile: ").append(currentTile.getTileName()).append("\n");
		tileInfo.append("Side: ").append(currentTile.getFacing()).append("\n\n");
		
		tileInfo.append("Clearings:\n");
		ArrayList<ClearingDetail> clearings = currentTile.getClearings();
		for (ClearingDetail clearing : clearings) {
			tileInfo.append("  ").append(clearing.getNum()).append(": ");
			
			// Enhanced clearing type description
			String clearingDesc = getClearingTypeDescription(clearing);
			tileInfo.append(clearingDesc);
			
			// Show magic colors if any
			ArrayList<ColorMagic> colors = clearing.getClearingColorMagic();
			if (!colors.isEmpty()) {
				tileInfo.append(" (Magic: ");
				boolean first = true;
				for (ColorMagic cm : colors) {
					if (!first) tileInfo.append(", ");
					tileInfo.append(cm.getColorName());
					first = false;
				}
				tileInfo.append(")");
			}
			
			// Show dwelling/special locations
			StringBuilder locationInfo = new StringBuilder();
			
			// Check for dwelling
			RealmComponent dwelling = clearing.getDwelling();
			System.out.println("DEBUG: Checking dwelling for clearing " + clearing.getNum() + ", found: " + (dwelling != null ? dwelling.getGameObject().getName() : "null"));
			if (dwelling != null) {
				if (locationInfo.length() > 0) locationInfo.append(", ");
				locationInfo.append(dwelling.getGameObject().getName());
			}
			
			// Check for guild
			RealmComponent guild = clearing.getGuild();
			if (guild != null) {
				if (locationInfo.length() > 0) locationInfo.append(", ");
				locationInfo.append(guild.getGameObject().getName());
			}
			
			// Check for red specials
			ArrayList<RealmComponent> redSpecials = clearing.getRedSpecials();
			for (RealmComponent rs : redSpecials) {
				if (locationInfo.length() > 0) locationInfo.append(", ");
				locationInfo.append(rs.getGameObject().getName());
			}
			
			// Show what's visible in each clearing (only what this character can see)
			Collection<RealmComponent> components = clearing.getClearingComponentsInPlainSight(character);
			for (RealmComponent rc : components) {
				if (locationInfo.length() > 0) locationInfo.append(", ");
				locationInfo.append(rc.getGameObject().getName());
			}
			
			if (locationInfo.length() > 0) {
				tileInfo.append(" [Contains: ").append(locationInfo.toString()).append("]");
			}
			
			tileInfo.append("\n");
		}
		
		currentTileDetailsArea.setText(tileInfo.toString());
		
		// Adjacent tiles
		StringBuilder adjInfo = new StringBuilder();
		adjInfo.append("Adjacent Tiles:\n");
		
		Collection<TileComponent> adjacentTiles = currentTile.getAllAdjacentTiles();
		for (TileComponent adjTile : adjacentTiles) {
			adjInfo.append("  ").append(adjTile.getTileName()).append("\n");
		}
		
		if (adjacentTiles.isEmpty()) {
			adjInfo.append("  None (edge of map)\n");
		}
		
		adjacentTilesArea.setText(adjInfo.toString());
	}
	
	private void updateMapBrowser() {
		tileSelectorModel.removeAllElements();
		
		if (mapView != null) {
			Collection<TileComponent> tiles = mapView.getTiles();
			List<TileComponent> sortedTiles = new ArrayList<>(tiles);
			sortedTiles.sort((a, b) -> a.getTileName().compareTo(b.getTileName()));
			
			for (TileComponent tile : sortedTiles) {
				tileSelectorModel.addElement(new TileOption(tile));
			}
		}
	}
	
	private void updateSelectedTileInfo() {
		TileOption selected = (TileOption) tileSelector.getSelectedItem();
		if (selected == null) return;
		
		TileComponent tile = selected.tile;
		StringBuilder info = new StringBuilder();
		
		info.append("Tile: ").append(tile.getTileName()).append("\n");
		info.append("Side: ").append(tile.getFacing()).append("\n\n");
		
		// Distance from current location
		TileLocation currentLoc = character.getCurrentLocation();
		if (currentLoc != null && currentLoc.tile != null) {
			if (tile.equals(currentLoc.tile)) {
				info.append("*** CURRENT LOCATION ***\n\n");
			} else {
				// Check if adjacent
				Collection<TileComponent> adjacent = currentLoc.tile.getAllAdjacentTiles();
				if (adjacent.contains(tile)) {
					info.append("*** ADJACENT TO CURRENT LOCATION ***\n\n");
				}
			}
		}
		
		info.append("Clearings:\n");
		ArrayList<ClearingDetail> clearings = tile.getClearings();
		for (ClearingDetail clearing : clearings) {
			info.append("  ").append(clearing.getNum()).append(": ");
			
			// Enhanced clearing type description
			String clearingDesc = getClearingTypeDescription(clearing);
			info.append(clearingDesc);
			
			// Show magic colors if any
			ArrayList<ColorMagic> colors = clearing.getClearingColorMagic();
			if (!colors.isEmpty()) {
				info.append(" (Magic: ");
				boolean first = true;
				for (ColorMagic cm : colors) {
					if (!first) info.append(", ");
					info.append(cm.getColorName());
					first = false;
				}
				info.append(")");
			}
			
			// Show public setup knowledge for all tiles, restrict dynamic content to current tile
			StringBuilder locationInfo = new StringBuilder();
			
			// Always show dwellings and guilds (public setup knowledge)
			RealmComponent dwelling = clearing.getDwelling();
			System.out.println("DEBUG: Map browser checking dwelling for clearing " + clearing.getNum() + ", found: " + (dwelling != null ? dwelling.getGameObject().getName() : "null"));
			if (dwelling != null) {
				if (locationInfo.length() > 0) locationInfo.append(", ");
				locationInfo.append(dwelling.getGameObject().getName());
			}
			
			RealmComponent guild = clearing.getGuild();
			if (guild != null) {
				if (locationInfo.length() > 0) locationInfo.append(", ");
				locationInfo.append(guild.getGameObject().getName());
			}
			
			// Always show red specials (permanent map features)
			ArrayList<RealmComponent> redSpecials = clearing.getRedSpecials();
			for (RealmComponent rs : redSpecials) {
				if (locationInfo.length() > 0) locationInfo.append(", ");
				locationInfo.append(rs.getGameObject().getName());
			}
			
			// Show face-down chits for all tiles (public setup knowledge)
			Collection<RealmComponent> allComponents = clearing.getClearingComponents();
			for (RealmComponent rc : allComponents) {
				// Skip things we already handled above
				if (rc.isDwelling() || rc.isGuild() || rc.isRedSpecial()) {
					continue;
				}
				
				// For non-current tiles, only show face-down chits and permanent structures
				if (!tile.equals(currentLoc.tile)) {
					// Show state chits and treasure locations as they're placed during setup
					if (rc.isStateChit()) {
						if (locationInfo.length() > 0) locationInfo.append(", ");
						// Check if the chit is face-up or face-down
						if (rc instanceof StateChitComponent) {
							StateChitComponent stateChit = (StateChitComponent) rc;
							if (stateChit.isFaceDown()) {
								locationInfo.append("Face-down chit");
							} else {
								locationInfo.append(rc.getGameObject().getName()); // Face-up, show what it is
							}
						} else {
							locationInfo.append("Unknown chit");
						}
					} else if (rc.isTreasureLocation()) {
						if (locationInfo.length() > 0) locationInfo.append(", ");
						locationInfo.append(rc.getGameObject().getName()); // Treasure locations are usually named
					}
				} else {
					// For current tile, show everything the character can see
					Collection<RealmComponent> visibleComponents = clearing.getClearingComponentsInPlainSight(character);
					for (RealmComponent visibleRc : visibleComponents) {
						// Skip things we already handled above
						if (visibleRc.isDwelling() || visibleRc.isGuild() || visibleRc.isRedSpecial()) {
							continue;
						}
						if (locationInfo.length() > 0) locationInfo.append(", ");
						locationInfo.append(visibleRc.getGameObject().getName());
					}
					break; // Only need to do this once for current tile
				}
			}
			
			if (locationInfo.length() > 0) {
				info.append(" [Contains: ").append(locationInfo.toString()).append("]");
			}
			info.append("\n");
		}
		
		info.append("\nAdjacent Tiles:\n");
		Collection<TileComponent> adjacentTiles = tile.getAllAdjacentTiles();
		for (TileComponent adjTile : adjacentTiles) {
			info.append("  ").append(adjTile.getTileName()).append("\n");
		}
		
		selectedTileInfoArea.setText(info.toString());
	}
	
	private void performMove() {
		System.out.println("DEBUG: performMove() called");
		ClearingOption selected = getSelectedClearingOption();
		if (selected == null) {
			System.out.println("DEBUG: No clearing selected");
			JOptionPane.showMessageDialog(this, "Please select a destination from the movement lists.");
			return;
		}
		System.out.println("DEBUG: Selected clearing: " + selected.clearing.shortString());
		
		// Confirm fatigue moves
		if (selected.requiresFatigue) {
			int result = JOptionPane.showConfirmDialog(this, 
				"This move requires fatigue. Continue?", 
				"Confirm Fatigue Move", 
				JOptionPane.YES_NO_OPTION);
			if (result != JOptionPane.YES_OPTION) {
				return;
			}
		}
		
		// Execute the move using the existing action system
		TileLocation destination = new TileLocation(selected.clearing);
		
		// Find the action control manager and execute the move
		CharacterActionControlManager acm = findActionControlManager();
		System.out.println("DEBUG: findActionControlManager returned: " + (acm != null ? "found" : "null"));
		if (acm != null) {
			// Check if a move action is already in progress
			if (acm.isCurrentlyRecordingAction("M")) {
				System.out.println("DEBUG: Move action already in progress, completing it directly");
				acm.completeCurrentMoveAction(destination);
			} else {
				System.out.println("DEBUG: Starting and completing move action directly");
				// For accessibility, we want to complete the entire move without map interaction
				// First start the action, then immediately complete it
				acm.recordExternalMoveAction(destination);
			}
			System.out.println("DEBUG: Move action completed");
			updateDisplay(); // Refresh the display after move
		} else {
			System.out.println("DEBUG: Action control manager not found");
			JOptionPane.showMessageDialog(this, "Unable to execute move - action system not available.");
		}
	}
	
	private void cancelMovement() {
		// Clear selections
		availableMovesListControl.clearSelection();
		possibleMovesListControl.clearSelection();
	}
	
	private ClearingOption getSelectedClearingOption() {
		ClearingOption selected = availableMovesListControl.getSelectedValue();
		if (selected == null) {
			selected = possibleMovesListControl.getSelectedValue();
		}
		return selected;
	}
	
	private CharacterActionControlManager findActionControlManager() {
		// Get the action control manager from the character's action panel
		if (gameHandler != null && gameHandler.getMainFrame() != null) {
			ICharacterFrame frame = gameHandler.getMainFrame().getCharacterFrame(character);
			if (frame instanceof CharacterFrame) {
				return ((CharacterFrame) frame).getActionPanel().getActionControlManager();
			}
		}
		return null;
	}
	
	private static String getClearingTypeDescription(ClearingDetail clearing) {
		System.out.println("DEBUG: getClearingTypeDescription called for clearing " + clearing.getNum());
		if (clearing.isNormal()) {
			return "normal (open ground)";
		} else if (clearing.isCave()) {
			return "caves (underground)";
		} else if (clearing.isWater()) {
			return "water (requires swimming/boat)";
		} else if (clearing.isMountain()) {
			return "mountain (difficult terrain)";
		} else if (clearing.isWoods()) {
			return "woods (forest)";
		} else {
			return clearing.getType();
		}
	}
	
	private static String getEdgeDescription(ClearingDetail edgeClearing, CharacterWrapper character) {
		String edgeType = edgeClearing.getType();
		// Edge clearings always lead off the map entirely - they're not connections to other tiles
		return edgeType + " edge of map";
	}
	
	private static String getPathDescription(ClearingDetail clearing, CharacterWrapper character) {
		TileLocation currentLoc = character.getCurrentLocation();
		if (currentLoc == null || currentLoc.clearing == null) {
			return "";
		}
		
		// Find the path connecting current location to this clearing
		PathDetail connectingPath = currentLoc.clearing.getConnectingPath(clearing);
		if (connectingPath != null) {
			String pathType = connectingPath.getType();
			if (pathType != null && !pathType.equals("normal")) {
				return "via " + pathType + " path";
			}
		}
		
		return ""; // Normal path, don't mention it
	}
	
	// Helper classes for list/combo box items
	private static class ClearingOption {
		public final ClearingDetail clearing;
		public final boolean requiresFatigue;
		public final CharacterWrapper character;
		
		public ClearingOption(ClearingDetail clearing, boolean requiresFatigue, CharacterWrapper character) {
			this.clearing = clearing;
			this.requiresFatigue = requiresFatigue;
			this.character = character;
		}
		
		@Override
		public String toString() {
			StringBuilder desc = new StringBuilder();
			
			// Handle edge clearings specially
			if (clearing.isEdge()) {
				desc.append("Leave game via ");
				desc.append(getEdgeDescription(clearing, character));
			} else {
				desc.append(clearing.getParent().getTileName());
				desc.append(" clearing ").append(clearing.getNum());
				
				// Add clearing type description
				String clearingType = getClearingTypeDescription(clearing);
				desc.append(" (").append(clearingType).append(")");
				
				// Add path description
				String pathDesc = getPathDescription(clearing, character);
				if (!pathDesc.isEmpty()) {
					desc.append(" - ").append(pathDesc);
				}
			}
			
			if (requiresFatigue) {
				desc.append(" [Fatigue Required]");
			}
			return desc.toString();
		}
	}
	
	private static class TileOption {
		public final TileComponent tile;
		
		public TileOption(TileComponent tile) {
			this.tile = tile;
		}
		
		@Override
		public String toString() {
			return tile.getTileName();
		}
	}
}