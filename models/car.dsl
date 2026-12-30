Attribute "partialProduct": {
	description: "Whether it is a part, and not a complete car",
	defaultValue: "false",
	type: "String",
	entityType: "Product"
}

# The parts
Product "Engine": {
	name: "Engine",
	isAbstract: true,
	partialProduct: "true"
}
Product "Petrol": {
	name: "Petrol engine",
	partialProduct: "true",
	implements: ["Engine"],
	excludes: ["Electric"]
}
Product "Electric": {
	name: "Electric engine",
	partialProduct: "true",
	implements: ["Engine"],
	excludes: ["Petrol"]
}
Product "Radio": {
	name: "Radio",
	isAbstract: true,
	partialProduct: "true"
}
Product "Bluetooth": {
	name: "Radio with Bluetooth",
	partialProduct: "true",
	implements: ["Radio"]
}
Product "USB": {
	name: "Radio with USB",
	partialProduct: "true",
	implements: ["Radio"]
}
Product "Towbar": {
	name: "Towbar",
	partialProduct: "true",
	requires: ["Petrol"]
}

# What all cars have
Product "Car": {
	name: "Car",
	isAbstract: true,
	requires: ["Engine"]
}
