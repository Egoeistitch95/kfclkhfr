package dev.golfgti.entity;

import java.util.List;
import net.minecraft.util.math.Box;

/** Pure box-sweep maths for outline collision. */
final class OutlineSweep {
	private OutlineSweep() {
	}

	/** How far of a move along one axis is left before any of these boxes, already shifted this far, meets any of those. */
	static double sweep(List<Box> mine, List<Box> theirs, boolean alongX, double move, double shiftX, double shiftZ) {
		final double slack = 1.0e-7;
		for (Box a : mine) {
			if (move == 0) {
				return 0;
			}
			double minX = a.minX + shiftX;
			double maxX = a.maxX + shiftX;
			double minZ = a.minZ + shiftZ;
			double maxZ = a.maxZ + shiftZ;
			for (Box b : theirs) {
				if (a.maxY <= b.minY + slack || a.minY >= b.maxY - slack) {
					continue;
				}
				if (alongX) {
					if (maxZ <= b.minZ + slack || minZ >= b.maxZ - slack) {
						continue;
					}
					if (move > 0 && b.minX >= maxX - slack) {
						move = Math.min(move, Math.max(0, b.minX - maxX));
					} else if (move < 0 && b.maxX <= minX + slack) {
						move = Math.max(move, Math.min(0, b.maxX - minX));
					}
				} else {
					if (maxX <= b.minX + slack || minX >= b.maxX - slack) {
						continue;
					}
					if (move > 0 && b.minZ >= maxZ - slack) {
						move = Math.min(move, Math.max(0, b.minZ - maxZ));
					} else if (move < 0 && b.maxZ <= minZ + slack) {
						move = Math.max(move, Math.min(0, b.maxZ - minZ));
					}
				}
			}
		}
		return move;
	}

	static boolean overlaps(List<Box> mine, List<Box> theirs, double dx, double dz) {
		final double inset = 0.1;
		for (Box a : mine) {
			for (Box b : theirs) {
				if (a.minX + dx + inset < b.maxX && a.maxX + dx - inset > b.minX && a.minZ + dz + inset < b.maxZ && a.maxZ + dz - inset > b.minZ
						&& a.minY < b.maxY && a.maxY > b.minY) {
					return true;
				}
			}
		}
		return false;
	}
}
