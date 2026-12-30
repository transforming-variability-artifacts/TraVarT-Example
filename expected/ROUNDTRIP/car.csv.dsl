Attribute "partialProduct": {
	description: "Specifies if the given product is a partial one",
	defaultValue: "false",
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
Product "STANDARD_MODEL_NAME": {
	name: "STANDARD_MODEL_NAME",
	isAbstract: false,
	partialProduct: "true",
	uvlConstraints: "Towbar => Petrol",
	uvlFeature: "STANDARD_MODEL_NAME",
	requires: ["Engine"]
}
Product "Engine": {
	name: "Engine",
	isAbstract: false,
	partialProduct: "true",
	uvlGroup: "1.1 mandatory STANDARD_MODEL_NAME",
	uvlFeature: "Engine",
	implements: ["STANDARD_MODEL_NAME"]
}
Product "Electric": {
	name: "Electric",
	isAbstract: false,
	partialProduct: "true",
	uvlGroup: "1.1 alternative Engine",
	uvlFeature: "Electric",
	implements: ["Engine"],
	excludes: ["Petrol"]
}
Product "Petrol": {
	name: "Petrol",
	isAbstract: false,
	partialProduct: "true",
	uvlGroup: "1.2 alternative Engine",
	uvlFeature: "Petrol",
	implements: ["Engine"],
	excludes: ["Electric"]
}
Product "Radio": {
	name: "Radio",
	isAbstract: false,
	partialProduct: "true",
	uvlGroup: "2.1 optional STANDARD_MODEL_NAME",
	uvlFeature: "Radio",
	implements: ["STANDARD_MODEL_NAME"],
	requires: ["Connection"]
}
Product "Connection": {
	name: "Connection",
	isAbstract: false,
	partialProduct: "true",
	uvlGroup: "1.1 mandatory Radio",
	uvlFeature: "Connection",
	implements: ["Radio"]
}
Product "Bluetooth": {
	name: "Bluetooth",
	isAbstract: false,
	partialProduct: "true",
	uvlGroup: "1.1 or Connection",
	uvlFeature: "Bluetooth",
	implements: ["Connection"]
}
Product "USB": {
	name: "USB",
	isAbstract: false,
	partialProduct: "true",
	uvlGroup: "1.2 or Connection",
	uvlFeature: "USB",
	implements: ["Connection"]
}
Product "Towbar": {
	name: "Towbar",
	isAbstract: false,
	partialProduct: "true",
	uvlGroup: "2.2 optional STANDARD_MODEL_NAME",
	uvlFeature: "Towbar",
	implements: ["STANDARD_MODEL_NAME"],
	requires: ["Petrol"]
}
Product "STANDARD_MODEL_NAME_product": {
	name: "STANDARD_MODEL_NAME_product",
	isAbstract: true,
	requires: ["STANDARD_MODEL_NAME","Engine"]
}
Constraint "C1": {
	definition: "Engine, Electric, Petrol -> Engine implies Electric or Petrol"
}
Constraint "C2": {
	definition: "Connection, Bluetooth, USB -> Connection implies Bluetooth or USB"
}
