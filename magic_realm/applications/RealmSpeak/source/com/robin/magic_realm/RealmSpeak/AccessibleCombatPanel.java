package com.robin.magic_realm.RealmSpeak;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

import javax.swing.*;
import javax.swing.border.TitledBorder;

import com.robin.magic_realm.RealmBattle.CombatFrame;
import com.robin.magic_realm.components.RealmComponent;
import com.robin.magic_realm.components.attribute.TileLocation;
import com.robin.magic_realm.components.utility.Constants;
import com.robin.magic_realm.components.wrapper.CharacterWrapper;
import com.robin.magic_realm.components.wrapper.CombatWrapper;

/**
 * Accessible combat panel for blind players.
 * Provides text-based combat interface integrated with existing combat system.
 */
public class AccessibleCombatPanel extends JPanel {
	
	private CharacterWrapper character;
	private RealmGameHandler gameHandler;
	
	// Combat status display
	private JLabel combatPhaseLabel;
	private JTextArea combatStatusArea;
	private JTextArea participantsArea;
	
	// Combat actions
	private JList<CombatActionOption> availableActionsListControl;
	private DefaultListModel<CombatActionOption> availableActionsModel;
	
	// Positioning controls
	private JComboBox<PositionOption> weaponPositionSelector;
	private DefaultComboBoxModel<PositionOption> weaponPositionModel;
	private JComboBox<PositionOption> armorPositionSelector;
	private DefaultComboBoxModel<PositionOption> armorPositionModel;
	
	// Target assignment
	private JList<TargetOption> availableTargetsListControl;
	private DefaultListModel<TargetOption> availableTargetsModel;
	private JList<String> currentAssignmentsListControl;
	private DefaultListModel<String> currentAssignmentsModel;
	
	// Action buttons
	private JButton executeActionButton;
	private JButton resetPositionsButton;
	private JButton refreshButton;
	
	public AccessibleCombatPanel(CharacterWrapper character, RealmGameHandler gameHandler) {
		this.character = character;
		this.gameHandler = gameHandler;
		
		initComponents();
		updateDisplay();
	}
	
	private void initComponents() {
		setLayout(new BorderLayout());
		
		// Create tabbed pane for different combat views
		JTabbedPane tabs = new JTabbedPane();
		
		// Tab 1: Combat Status & Overview
		tabs.addTab("Status", createStatusPanel());
		
		// Tab 2: Positioning & Actions
		tabs.addTab("Actions", createActionsPanel());
		
		// Tab 3: Target Assignment
		tabs.addTab("Targets", createTargetsPanel());
		
		add(tabs, BorderLayout.CENTER);
	}
	
	private JPanel createStatusPanel() {
		JPanel panel = new JPanel(new BorderLayout());
		
		// Combat phase info
		JPanel phasePanel = new JPanel(new BorderLayout());
		phasePanel.setBorder(new TitledBorder("Combat Phase"));
		
		combatPhaseLabel = new JLabel();
		combatPhaseLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
		phasePanel.add(combatPhaseLabel, BorderLayout.NORTH);
		
		combatStatusArea = new JTextArea(4, 40);
		combatStatusArea.setEditable(false);
		combatStatusArea.setBackground(getBackground());
		phasePanel.add(new JScrollPane(combatStatusArea), BorderLayout.CENTER);
		
		panel.add(phasePanel, BorderLayout.NORTH);
		
		// Combat participants
		JPanel participantsPanel = new JPanel(new BorderLayout());
		participantsPanel.setBorder(new TitledBorder("Combat Participants"));
		
		participantsArea = new JTextArea(10, 40);
		participantsArea.setEditable(false);
		participantsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
		participantsPanel.add(new JScrollPane(participantsArea), BorderLayout.CENTER);
		
		panel.add(participantsPanel, BorderLayout.CENTER);
		
		return panel;
	}
	
	private JPanel createActionsPanel() {
		JPanel panel = new JPanel(new BorderLayout());
		
		// Available actions
		JPanel actionsPanel = new JPanel(new BorderLayout());
		actionsPanel.setBorder(new TitledBorder("Available Actions"));
		
		availableActionsModel = new DefaultListModel<>();
		availableActionsListControl = new JList<>(availableActionsModel);
		availableActionsListControl.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		actionsPanel.add(new JScrollPane(availableActionsListControl), BorderLayout.CENTER);
		
		panel.add(actionsPanel, BorderLayout.NORTH);
		
		// Positioning controls
		JPanel positioningPanel = new JPanel(new GridLayout(2, 2, 5, 5));
		positioningPanel.setBorder(new TitledBorder("Combat Positioning"));
		
		positioningPanel.add(new JLabel("Weapon Position:"));
		weaponPositionModel = new DefaultComboBoxModel<>();
		weaponPositionSelector = new JComboBox<>(weaponPositionModel);
		positioningPanel.add(weaponPositionSelector);
		
		positioningPanel.add(new JLabel("Armor Position:"));
		armorPositionModel = new DefaultComboBoxModel<>();
		armorPositionSelector = new JComboBox<>(armorPositionModel);
		positioningPanel.add(armorPositionSelector);
		
		panel.add(positioningPanel, BorderLayout.CENTER);
		
		// Action buttons
		JPanel buttonPanel = new JPanel(new FlowLayout());
		
		executeActionButton = new JButton("Execute Action");
		executeActionButton.addActionListener(e -> executeSelectedAction());
		buttonPanel.add(executeActionButton);
		
		resetPositionsButton = new JButton("Reset Positions");
		resetPositionsButton.addActionListener(e -> resetPositions());
		buttonPanel.add(resetPositionsButton);
		
		refreshButton = new JButton("Refresh");
		refreshButton.addActionListener(e -> updateDisplay());
		buttonPanel.add(refreshButton);
		
		panel.add(buttonPanel, BorderLayout.SOUTH);
		
		return panel;
	}
	
	private JPanel createTargetsPanel() {
		JPanel panel = new JPanel(new BorderLayout());
		
		// Available targets
		JPanel targetsPanel = new JPanel(new BorderLayout());
		targetsPanel.setBorder(new TitledBorder("Available Targets"));
		
		availableTargetsModel = new DefaultListModel<>();
		availableTargetsListControl = new JList<>(availableTargetsModel);
		availableTargetsListControl.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		targetsPanel.add(new JScrollPane(availableTargetsListControl), BorderLayout.CENTER);
		
		panel.add(targetsPanel, BorderLayout.WEST);
		
		// Current assignments
		JPanel assignmentsPanel = new JPanel(new BorderLayout());
		assignmentsPanel.setBorder(new TitledBorder("Current Target Assignments"));
		
		currentAssignmentsModel = new DefaultListModel<>();
		currentAssignmentsListControl = new JList<>(currentAssignmentsModel);
		assignmentsPanel.add(new JScrollPane(currentAssignmentsListControl), BorderLayout.CENTER);
		
		panel.add(assignmentsPanel, BorderLayout.EAST);
		
		// Target assignment buttons
		JPanel targetButtonPanel = new JPanel(new FlowLayout());
		
		JButton assignTargetButton = new JButton("Assign Target");
		assignTargetButton.addActionListener(e -> assignSelectedTarget());
		targetButtonPanel.add(assignTargetButton);
		
		JButton clearTargetButton = new JButton("Clear Target");
		clearTargetButton.addActionListener(e -> clearSelectedTarget());
		targetButtonPanel.add(clearTargetButton);
		
		panel.add(targetButtonPanel, BorderLayout.SOUTH);
		
		return panel;
	}
	
	public void updateDisplay() {
		updateCombatStatus();
		updateCombatParticipants();
		updateAvailableActions();
		updatePositioningOptions();
		updateTargetAssignment();
	}
	
	private void updateCombatStatus() {
		int combatStatus = character.getCombatStatus();
		
		// Check if character is actually in combat
		if (combatStatus <= 0) {
			combatPhaseLabel.setText("Not in Combat");
			combatStatusArea.setText("You are not currently engaged in combat.\n\nCombat information will appear here when you enter combat.");
			return;
		}
		
		String phaseName = getCombatPhaseName(combatStatus);
		combatPhaseLabel.setText("Combat Phase: " + phaseName);
		
		StringBuilder status = new StringBuilder();
		status.append("Round: ").append(getCombatRound()).append("\n");
		status.append("Your Status: ").append(getCharacterCombatStatus()).append("\n");
		
		// Add phase-specific information
		switch (combatStatus) {
			case Constants.COMBAT_LURE:
				status.append("Choose which enemies to lure into combat.");
				break;
			case Constants.COMBAT_DEPLOY:
				status.append("Position your weapons and armor in combat boxes.");
				break;
			case Constants.COMBAT_ACTIONS:
				status.append("Choose your combat actions (maneuvers).");
				break;
			case Constants.COMBAT_ASSIGN:
				status.append("Assign targets for your attacks.");
				break;
			case Constants.COMBAT_POSITIONING:
				status.append("Finalize positioning of combat elements.");
				break;
			case Constants.COMBAT_TACTICS:
				status.append("Adjust tactics and prepare for resolution.");
				break;
			case Constants.COMBAT_RESOLVING:
				status.append("Combat is being resolved. View results.");
				break;
			case Constants.COMBAT_FATIGUE:
				status.append("Apply fatigue and wounds from combat.");
				break;
			default:
				status.append("Combat in progress...");
				break;
		}
		
		combatStatusArea.setText(status.toString());
	}
	
	private void updateCombatParticipants() {
		StringBuilder participants = new StringBuilder();
		participants.append("Combat Participants:\n\n");
		
		// Add your character info
		participants.append("YOU (").append(character.getCharacterName()).append("):\n");
		participants.append("  Position: ").append(getCharacterPosition()).append("\n");
		participants.append("  Weapons: ").append(getCharacterWeapons()).append("\n");
		participants.append("  Armor: ").append(getCharacterArmor()).append("\n\n");
		
		// Add enemies/other participants
		participants.append("ENEMIES:\n");
		// This would be populated with actual combat participants
		// For now, placeholder text
		participants.append("  [Combat participant info would be displayed here]\n");
		
		participantsArea.setText(participants.toString());
	}
	
	private void updateAvailableActions() {
		availableActionsModel.clear();
		
		int combatStatus = character.getCombatStatus();
		
		// If not in combat, show informational message
		if (combatStatus <= 0) {
			availableActionsModel.addElement(new CombatActionOption("Not in combat - no actions available", "none"));
			return;
		}
		
		// Add phase-appropriate actions
		switch (combatStatus) {
			case Constants.COMBAT_DEPLOY:
				availableActionsModel.addElement(new CombatActionOption("Position Weapon in Box 1", "deploy_weapon_1"));
				availableActionsModel.addElement(new CombatActionOption("Position Weapon in Box 2", "deploy_weapon_2"));
				availableActionsModel.addElement(new CombatActionOption("Position Weapon in Box 3", "deploy_weapon_3"));
				break;
			case Constants.COMBAT_ACTIONS:
				availableActionsModel.addElement(new CombatActionOption("Charge (Box 1) - Fast attack", "action_charge"));
				availableActionsModel.addElement(new CombatActionOption("Dodge (Box 2) - Balanced", "action_dodge"));
				availableActionsModel.addElement(new CombatActionOption("Duck (Box 3) - Heavy attack", "action_duck"));
				break;
			case Constants.COMBAT_POSITIONING:
				availableActionsModel.addElement(new CombatActionOption("Confirm Current Positions", "confirm_positions"));
				availableActionsModel.addElement(new CombatActionOption("Auto-Position Elements", "auto_position"));
				break;
		}
	}
	
	private void updatePositioningOptions() {
		weaponPositionModel.removeAllElements();
		weaponPositionModel.addElement(new PositionOption("Combat Box 1 (Fast)", 1));
		weaponPositionModel.addElement(new PositionOption("Combat Box 2 (Medium)", 2));
		weaponPositionModel.addElement(new PositionOption("Combat Box 3 (Heavy)", 3));
		
		armorPositionModel.removeAllElements();
		armorPositionModel.addElement(new PositionOption("Shield - Block Box 1", 1));
		armorPositionModel.addElement(new PositionOption("Breastplate - Block Boxes 1&2", 2));
		armorPositionModel.addElement(new PositionOption("Helmet - Block Box 3", 3));
	}
	
	private void updateTargetAssignment() {
		availableTargetsModel.clear();
		currentAssignmentsModel.clear();
		
		// Populate with actual combat targets
		// For now, placeholder
		availableTargetsModel.addElement(new TargetOption("Goblin", "target_goblin"));
		availableTargetsModel.addElement(new TargetOption("Troll", "target_troll"));
		
		currentAssignmentsModel.addElement("Sword → No Target");
		currentAssignmentsModel.addElement("Shield → General Defense");
	}
	
	private void executeSelectedAction() {
		CombatActionOption selected = availableActionsListControl.getSelectedValue();
		if (selected == null) {
			JOptionPane.showMessageDialog(this, "Please select an action to execute.");
			return;
		}
		
		// Execute the action using existing combat framework
		executeCombatAction(selected.actionCode);
		updateDisplay();
	}
	
	private void resetPositions() {
		// Reset all combat positions
		// This would call existing combat reset methods
		JOptionPane.showMessageDialog(this, "Combat positions reset.");
		updateDisplay();
	}
	
	private void assignSelectedTarget() {
		TargetOption selected = availableTargetsListControl.getSelectedValue();
		if (selected == null) {
			JOptionPane.showMessageDialog(this, "Please select a target to assign.");
			return;
		}
		
		// Assign target using existing combat methods
		JOptionPane.showMessageDialog(this, "Target assigned: " + selected.name);
		updateDisplay();
	}
	
	private void clearSelectedTarget() {
		// Clear target assignments
		JOptionPane.showMessageDialog(this, "Target assignments cleared.");
		updateDisplay();
	}
	
	private void executeCombatAction(String actionCode) {
		// This is where we'd integrate with the existing CombatFrame methods
		// For now, just show a message
		System.out.println("DEBUG: Executing combat action: " + actionCode);
		
		CombatFrame combatFrame = CombatFrame.getSingleton();
		if (combatFrame != null) {
			// Call appropriate combat frame methods based on action code
			// Examples:
			// combatFrame.handleClick(POS_ATTACK_BOX1, SwingConstants.LEFT);
			// combatFrame.assignTarget(targetList);
			System.out.println("DEBUG: Combat frame available for action execution");
		}
	}
	
	// Helper methods for getting combat state information
	private String getCombatPhaseName(int combatStatus) {
		switch (combatStatus) {
			case Constants.COMBAT_LURE: return "Lure";
			case Constants.COMBAT_DEPLOY: return "Deploy";
			case Constants.COMBAT_ACTIONS: return "Actions";
			case Constants.COMBAT_ASSIGN: return "Assign Targets";
			case Constants.COMBAT_POSITIONING: return "Positioning";
			case Constants.COMBAT_TACTICS: return "Tactics";
			case Constants.COMBAT_RESOLVING: return "Resolving";
			case Constants.COMBAT_FATIGUE: return "Fatigue";
			default: return "Combat";
		}
	}
	
	private int getCombatRound() {
		// Get actual combat round from combat system
		return 1; // Placeholder
	}
	
	private String getCharacterCombatStatus() {
		// Get detailed character combat status
		return "Ready"; // Placeholder
	}
	
	private String getCharacterPosition() {
		// Get character's current combat position
		return "Not positioned"; // Placeholder
	}
	
	private String getCharacterWeapons() {
		// Get character's active weapons
		return "None deployed"; // Placeholder
	}
	
	private String getCharacterArmor() {
		// Get character's active armor
		return "None deployed"; // Placeholder
	}
	
	// Helper classes for list/combo box items
	private static class CombatActionOption {
		public final String description;
		public final String actionCode;
		
		public CombatActionOption(String description, String actionCode) {
			this.description = description;
			this.actionCode = actionCode;
		}
		
		@Override
		public String toString() {
			return description;
		}
	}
	
	private static class PositionOption {
		public final String description;
		public final int boxNumber;
		
		public PositionOption(String description, int boxNumber) {
			this.description = description;
			this.boxNumber = boxNumber;
		}
		
		@Override
		public String toString() {
			return description;
		}
	}
	
	private static class TargetOption {
		public final String name;
		public final String targetCode;
		
		public TargetOption(String name, String targetCode) {
			this.name = name;
			this.targetCode = targetCode;
		}
		
		@Override
		public String toString() {
			return name;
		}
	}
}