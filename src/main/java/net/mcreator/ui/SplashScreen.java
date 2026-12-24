/*
 * MCreator (https://mcreator.net/)
 * Copyright (C) 2020 Pylo and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package net.mcreator.ui;

import net.mcreator.Launcher;
import net.mcreator.io.OS;
import net.mcreator.ui.component.ProgressBar;
import net.mcreator.ui.component.SplashScreenPanel;
import net.mcreator.ui.init.UIRES;
import net.mcreator.util.image.ImageUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BaseMultiResolutionImage;

public class SplashScreen extends JWindow {

	private final ProgressBar initloadprogress = new ProgressBar();
	private final JLabel loadstate = new JLabel();

	private final static int CORNER_RADIUS = 10;
	private final static int SHADOW_RADIUS = 15;
	private final static int EXTEND_BORDER = 3;

	public SplashScreen() {
		Font splashFont = new Font("Sans-Serif", Font.PLAIN, 13);

		SplashScreenPanel imagePanel = new SplashScreenPanel(getSplashImage(false), CORNER_RADIUS, SHADOW_RADIUS,
				EXTEND_BORDER, (Launcher.version != null && Launcher.version.isSnapshot()), new Color(50, 50, 50));
		int shadowPadding = imagePanel.getBorderExtension();
		int labelX = shadowPadding + 40;

		imagePanel.setLayout(null);

		JLabel label = new JLabel(
				"<html><p>3AM·SinoMCreator is based on MCreator, a Minecraft mod making toolkit developed by Pylo.</p>"
						+ "<p style='margin-top:-2'>Minecraft is a registered trademark of Mojang. 3AM·SinoMCreator is not an official Minecraft product.</p>"
						+ "<p style='margin-top:-2'>It is not approved by or associated with Mojang or Microsoft.</p>");
		label.setFont(splashFont.deriveFont(10f));
		label.setForeground(Color.white);
		label.setBounds(labelX, shadowPadding + 314, 545, 50);
		imagePanel.add(label);

		// Stacked 3AM. / SINOMCREATOR lockup supplied by the project owner.
		JLabel logo = new JLabel(UIRES.SVG.getBuiltIn("logo", 208, 136));
		logo.setBounds(labelX, shadowPadding + 30, 208, 136);
		imagePanel.add(logo);

		JLabel version = new JLabel(
				"VERSION " + (Launcher.version != null ? Launcher.version.getMajorString() : "1234.5"));
		version.setFont(splashFont.deriveFont(18f));
		version.setForeground(Color.white);
		version.setBounds(labelX, shadowPadding + 171, 400, 34);
		imagePanel.add(version);

		if (Launcher.version != null && Launcher.version.isSnapshot()) {
			JLabel snapshot = new JLabel("Snapshot - not for production use!");
			snapshot.setFont(splashFont.deriveFont(14f));
			snapshot.setForeground(new Color(255, 92, 82));
			snapshot.setBounds(labelX, shadowPadding + 202, 400, 22);
			imagePanel.add(snapshot);
		}

		initloadprogress.setOpaque(false);
		initloadprogress.setForeground(Color.white);
		initloadprogress.setMaximalValue(100);
		initloadprogress.init();
		initloadprogress.setBounds(labelX, shadowPadding + 286, 568, 3);
		imagePanel.add(initloadprogress);

		loadstate.setFont(splashFont.deriveFont(12f));
		loadstate.setForeground(Color.white);
		loadstate.setBounds(labelX, shadowPadding + 232, 500, 26);
		imagePanel.add(loadstate);

		add(imagePanel);

		// Catch any exceptions that might get thrown when working with systems that don't support window transparency.
		try {
			setBackground(new Color(0, 0, 0, 0));
		} catch (Exception ignored) {
		}

		// If MacOS >=26, disable native shadow to stop liquid glass border
		try {
			if (OS.getOS() == OS.MAC && Integer.parseInt(System.getProperty("os.version").split("\\.")[0]) >= 26) {
				getRootPane().putClientProperty("Window.shadow", Boolean.FALSE);
			}
		} catch (Exception ignored) {
		}

		setSize(imagePanel.getSize());
		setLocationRelativeTo(null);
		setVisible(true);
		setAlwaysOnTop(true); // this may work instead of toFront on some systems
		requestFocus();
		requestFocusInWindow();
		toFront();
		setAlwaysOnTop(false); // however, we don't want to keep splash on top all the time
	}

	public void setProgress(int percentage, String message) {
		SwingUtilities.invokeLater(() -> {
			initloadprogress.setCurrentValue(percentage);
			loadstate.setText(message);
		});
	}

	public static BaseMultiResolutionImage getSplashImage(boolean darken) {
		Image splash2x = UIRES.getBuiltIn("splash").getImage();
		Image splash1x = ImageUtils.resizeAA(splash2x, splash2x.getWidth(null) / 2, splash2x.getHeight(null) / 2);
		if (darken) {
			splash1x = ImageUtils.darken(ImageUtils.toBufferedImage(splash1x));
			splash2x = ImageUtils.darken(ImageUtils.toBufferedImage(splash2x));
		}
		return new BaseMultiResolutionImage(splash1x, splash2x);
	}

}
