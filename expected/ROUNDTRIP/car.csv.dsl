Attribute "partialProduct": {
	description: "Specifies if the given product is a partial one",
	defaultValue: "false",
	type: "String",
	entityType: "Product"
}
Attribute "doplerVisibility": {
	type: "String",
	entityType: "Product"
}
Attribute "doplerRange": {
	type: "String",
	entityType: "Product"
}
Attribute "doplerPosition": {
	type: "Number",
	entityType: "Product"
}
Attribute "doplerCardinality": {
	type: "String",
	entityType: "Product"
}
Attribute "doplerQuestion": {
	type: "String",
	entityType: "Product"
}
Attribute "doplerRules": {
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
	doplerVisibility: "true",
	doplerRange: "Petrol | Electric",
	doplerPosition: 1.0,
	doplerCardinality: "1:1",
	doplerQuestion: "Which engine does the car have?",
	uvlGroup: "1.1 mandatory STANDARD_MODEL_NAME",
	uvlFeature: "Engine {doplerVisibility 'true', doplerRange 'Petrol | Electric', doplerPosition 1, doplerCardinality '1:1', doplerQuestion 'Which engine does the car have?'}",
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
	doplerVisibility: "true",
	doplerPosition: 2.0,
	doplerQuestion: "Does the car have a radio?",
	uvlGroup: "2.1 optional STANDARD_MODEL_NAME",
	uvlFeature: "Radio {doplerVisibility 'true', doplerPosition 2, doplerQuestion 'Does the car have a radio?'}",
	implements: ["STANDARD_MODEL_NAME"],
	requires: ["Connection"]
}
Product "Connection": {
	name: "Connection",
	isAbstract: false,
	partialProduct: "true",
	doplerVisibility: "getValue(Radio)",
	doplerRange: "Bluetooth | USB",
	doplerPosition: 3.0,
	doplerCardinality: "1:2",
	doplerQuestion: "Which connections does the radio have?",
	uvlGroup: "1.1 mandatory Radio",
	uvlFeature: "Connection {doplerVisibility 'getValue(Radio)', doplerRange 'Bluetooth | USB', doplerPosition 3, doplerCardinality '1:2', doplerQuestion 'Which connections does the radio have?'}",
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
	doplerVisibility: "true",
	doplerRules: "if (getValue(Towbar)) {Engine = Petrol;}",
	doplerPosition: 4.0,
	doplerQuestion: "Does the car have a towbar?",
	uvlGroup: "2.2 optional STANDARD_MODEL_NAME",
	uvlFeature: "Towbar {doplerVisibility 'true', doplerRules 'if (getValue(Towbar)) {Engine = Petrol;}', doplerPosition 4, doplerQuestion 'Does the car have a towbar?'}",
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
