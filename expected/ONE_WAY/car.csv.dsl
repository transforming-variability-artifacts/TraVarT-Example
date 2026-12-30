Attribute "partialProduct": {
	description: "Specifies if the given product is a partial one",
	defaultValue: "false",
	type: "String",
	entityType: "Product"
}
Product "STANDARD_MODEL_NAME": {
	name: "STANDARD_MODEL_NAME",
	isAbstract: false,
	partialProduct: "true"
}
Product "Electric": {
	name: "Electric",
	isAbstract: false,
	partialProduct: "true",
	implements: ["STANDARD_MODEL_NAME"],
	excludes: ["Petrol"]
}
Product "Petrol": {
	name: "Petrol",
	isAbstract: false,
	partialProduct: "true",
	implements: ["STANDARD_MODEL_NAME"],
	excludes: ["Electric"]
}
Product "Radio": {
	name: "Radio",
	isAbstract: false,
	partialProduct: "true",
	implements: ["STANDARD_MODEL_NAME"]
}
Product "Bluetooth": {
	name: "Bluetooth",
	isAbstract: false,
	partialProduct: "true",
	implements: ["Radio"]
}
Product "USB": {
	name: "USB",
	isAbstract: false,
	partialProduct: "true",
	implements: ["Radio"]
}
Product "Towbar": {
	name: "Towbar",
	isAbstract: false,
	partialProduct: "true",
	implements: ["STANDARD_MODEL_NAME"],
	requires: ["Petrol"]
}
Product "STANDARD_MODEL_NAME_product": {
	name: "STANDARD_MODEL_NAME_product",
	isAbstract: true,
	requires: ["STANDARD_MODEL_NAME"]
}
Constraint "C1": {
	definition: "STANDARD_MODEL_NAME, Electric, Petrol -> STANDARD_MODEL_NAME implies Electric or Petrol"
}
Constraint "C2": {
	definition: "Radio, Bluetooth, USB -> Radio implies Bluetooth or USB"
}
