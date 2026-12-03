/*******************************************************************************
 * Copyright (c) 2026 Lars Vogel and others.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     Lars Vogel - initial API and implementation
 *******************************************************************************/

package org.eclipse.gef.examples.theming.model;

import static org.eclipse.gef.examples.theming.model.Column.Key.FOREIGN;
import static org.eclipse.gef.examples.theming.model.Column.Key.NONE;
import static org.eclipse.gef.examples.theming.model.Column.Key.PRIMARY;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.eclipse.draw2d.geometry.Point;

/** The sample content of the view: the database schema of a web shop. */
@SuppressWarnings("nls") // sample data
public class SchemaDiagram {

	private final List<TableNode> tables = new ArrayList<>();

	/**
	 * Creates the diagram. The tables are placed, and their columns ordered, so that no two foreign keys cross.
	 */
	public SchemaDiagram() {
		TableNode category = table("category", 20, 314, id(), column("name", "varchar"));
		TableNode customer = table("customer", 245, 137, id(), column("name", "varchar"), column("email", "varchar"));
		TableNode product = table("product", 245, 297, id(), foreignKey("category_id"), column("title", "varchar"),
				column("price", "decimal"));
		TableNode address = table("address", 470, 30, id(), foreignKey("customer_id"), column("street", "varchar"),
				column("city", "varchar"));
		TableNode review = table("review", 470, 200, id(), foreignKey("customer_id"), foreignKey("product_id"),
				column("rating", "int"));
		TableNode orders = table("orders", 695, 103, id(), foreignKey("address_id"), foreignKey("customer_id"),
				column("status", "varchar"));
		TableNode payment = table("payment", 920, 30, id(), foreignKey("order_id"), column("amount", "decimal"));
		TableNode orderItem = table("order_item", 920, 263, id(), foreignKey("order_id"), foreignKey("product_id"),
				column("quantity", "int"));

		address.addReference("customer_id", customer);
		orders.addReference("customer_id", customer);
		orders.addReference("address_id", address);
		payment.addReference("order_id", orders);
		orderItem.addReference("order_id", orders);
		orderItem.addReference("product_id", product);
		product.addReference("category_id", category);
		review.addReference("product_id", product);
		review.addReference("customer_id", customer);
	}

	public List<TableNode> getTables() {
		return Collections.unmodifiableList(tables);
	}

	private TableNode table(String name, int x, int y, Column... columns) {
		TableNode table = new TableNode(name, new Point(x, y), List.of(columns));
		tables.add(table);
		return table;
	}

	private static Column id() {
		return new Column("id", "bigint", PRIMARY);
	}

	private static Column foreignKey(String name) {
		return new Column(name, "bigint", FOREIGN);
	}

	private static Column column(String name, String type) {
		return new Column(name, type, NONE);
	}
}
