Attribute "partialProduct": {
	description: "Specifies if the given product is a partial one",
	defaultValue: "false",
	type: "String",
	entityType: "Product"
}
Attribute "description": {
	type: "String",
	entityType: "Product"
}
Attribute "uvlConstraints": {
	description: "The constraints of the UVL model",
	defaultValue: "",
	type: "String",
	entityType: "Product"
}
Attribute "uvlFeature": {
	description: "The feature in the UVL model",
	defaultValue: "",
	type: "String",
	entityType: "Product"
}
Attribute "uvlGroup": {
	description: "The group in the UVL model: its number, the position of the feature, its type and the feature above it",
	defaultValue: "",
	type: "String",
	entityType: "Product"
}
Product "Car": {
	name: "Car",
	isAbstract: false,
	partialProduct: "true",
	uvlConstraints: "Towbar => Petrol",
	uvlFeature: "Car",
	requires: ["Engine"]
}
Product "Engine": {
	name: "Engine",
	isAbstract: true,
	partialProduct: "true",
	uvlGroup: "1.1 mandatory Car",
	uvlFeature: "Engine {abstract true}",
	implements: ["Car"]
}
Product "Petrol": {
	name: "Petrol",
	isAbstract: false,
	partialProduct: "true",
	uvlGroup: "1.1 alternative Engine",
	uvlFeature: "Petrol",
	implements: ["Engine"],
	excludes: ["Electric"]
}
Product "Electric": {
	name: "Electric",
	isAbstract: false,
	partialProduct: "true",
	uvlGroup: "1.2 alternative Engine",
	uvlFeature: "Electric",
	implements: ["Engine"],
	excludes: ["Petrol"]
}
Product "Radio": {
	name: "Radio",
	isAbstract: false,
	partialProduct: "true",
	description: "A radio needs at least one connection.",
	uvlGroup: "2.1 optional Car",
	uvlFeature: "Radio {description 'A radio needs at least one connection.'}",
	implements: ["Car"]
}
Product "Bluetooth": {
	name: "Bluetooth",
	isAbstract: false,
	partialProduct: "true",
	uvlGroup: "1.1 or Radio",
	uvlFeature: "Bluetooth",
	implements: ["Radio"]
}
Product "USB": {
	name: "USB",
	isAbstract: false,
	partialProduct: "true",
	uvlGroup: "1.2 or Radio",
	uvlFeature: "USB",
	implements: ["Radio"]
}
Product "Towbar": {
	name: "Towbar",
	isAbstract: false,
	partialProduct: "true",
	uvlGroup: "2.2 optional Car",
	uvlFeature: "Towbar",
	implements: ["Car"],
	requires: ["Petrol"]
}
Product "Car_product": {
	name: "Car_product",
	isAbstract: true,
	requires: ["Car","Engine"]
}
Constraint "C1": {
	definition: "Radio, Bluetooth, USB -> Radio implies Bluetooth or USB"
}
