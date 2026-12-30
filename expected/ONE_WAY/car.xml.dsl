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
Product "Car": {
	name: "Car",
	isAbstract: false,
	partialProduct: "true",
	requires: ["Engine"]
}
Product "Engine": {
	name: "Engine",
	isAbstract: true,
	partialProduct: "true",
	implements: ["Car"]
}
Product "Petrol": {
	name: "Petrol",
	isAbstract: false,
	partialProduct: "true",
	implements: ["Engine"],
	excludes: ["Electric"]
}
Product "Electric": {
	name: "Electric",
	isAbstract: false,
	partialProduct: "true",
	implements: ["Engine"],
	excludes: ["Petrol"]
}
Product "Radio": {
	name: "Radio",
	isAbstract: false,
	partialProduct: "true",
	description: "A radio needs at least one connection.",
	implements: ["Car"]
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
