# Golf GTI Mk2 & Fleet — drivable vehicles for Minecraft 1.21.1 (Fabric)

A fleet of drivable vehicles built to behave like the real thing rather than like a fast minecart: a manual gearbox, engine figures taken from the real cars, ignition, fuel, lights, crash damage, wear and weather. The Volkswagen Golf Mk2 GTI is the original and the most detailed; the Mercedes-Benz 190 E, Volvo 240 estate, Porsche 944 S2, Dodge Ram 1500, Land Rover Defender 130, Mercedes-Benz 814, KrAZ-256B and Caterpillar D7G are driven the same way.

Around the vehicles the mod adds a customs workshop for repairs and tuning, a car shop and a garage in villages, a proving ground and two race tracks, a head unit that plays your own music, and cabin acoustics.

## The Golf GTI Mk2

The Golf is modelled on the 1984–1992 Volkswagen Golf Mk2 GTI 8V. The rest of the fleet is described under "The fleet" below.

## What the Golf does

- **Drivetrain with the real figures**: 1.8 l engine torque curve (155 N·m @ 3100 rpm, 112 PS @ 5500 rpm), the 020 five-speed gearbox ratios plus reverse, 3.67 final drive, front-wheel drive with a traction limit, aerodynamic drag and rolling resistance. Top speed lands near the real 190 km/h, 0–100 km/h takes about nine seconds.
- **Manual gearbox** (R-N-1-2-3-4-5) with an automatic clutch, rev limiter, engine braking and over-rev protection on downshifts. An optional shift assist changes gear for you.
- **Handling**: speed-dependent steering, a grip limit that makes the car understeer or slide, handbrake turns, less grip in rain and on ice, wheelspin when you launch too hard.
- **Ignition and fuel**: starter, 55 l tank that drains with engine load, fuel gauge and low-fuel lamp, refuelling from canisters. Water stalls the engine.
- **Lights**: side lights, dipped and main beam (they really light the road), brake lights, reversing lights, indicators that self-cancel when you straighten the wheel, hazard lights, illuminated dials.
- **Everything else**: horn, wipers, handbrake lever, four seats, a 27-slot boot, respray with any dye, running mobs over.
- **Visuals and sound**: custom 3D model with interior, tartan seats, turning wheels and steering wheel, body roll, squat and dive, exhaust and tyre smoke, an instrument cluster HUD, and synthesised engine, starter, horn, indicator, tyre and crash sounds.
- **Occupants** (since 1.20.5): whoever is aboard is posed at the controls instead of sitting as on a horse. Getting in, the figure comes over from where it stood, ducks under the roof and sits down. The driver holds the steering wheel and turns it, takes a hand to the gear lever for a gear change or while the clutch is held down, reaches for the handbrake, and works throttle, brake and clutch with the feet. On the motorbike the rider leans to the handlebars with the feet on the pegs, on the bulldozer a hand rests on each lever, and passengers sit with their hands in their laps. Hands and feet are aimed at the controls of each vehicle's own model, so this holds for the whole fleet. In first person (since 1.20.6) you see your own arms and legs at the controls when you look down or to the side: the figure is drawn without its head, and without a helmet or anything else worn on it, with the eye where its eyes would be; the mirrors still show you whole.
- **Trailer** (reworked in 1.20.7): sneak-use the car trailer behind a pickup, crew pickup, box truck or dump truck to hitch it, and use it to winch a car on or off. The coupling is rigid: the trailer is drawn along by its tractor in the same tick on the server and on every client, so it no longer drops back under hard acceleration or at speed, and it climbs a block as the tractor does. It is solid: other vehicles and trailers meet its deck and drawbar outline to outline, a trailer caught on a wall or a vehicle holds its tractor instead of slipping off the hitch, and it folds no further than 55° before it is dragged sideways. The deck is a floor: players, animals and dropped items stand on it and ride along, and with the ramps down it is walked up from behind. The car on the deck moves with it without lag.
- **Motorbike camera** (since 1.20.7): in first person the view leans into the corner with the bike (with *Camera roll* on in the settings).
- **Crashes by weight** (since 1.20.8): two vehicles that meet share the blow by their masses instead of each treating the other as a wall. A sports car that runs into the bulldozer is stopped and thrown back while the bulldozer is nudged by a metre or two a second; the bulldozer, the bus or a lorry ploughs on with a car before it and sweeps it out of the way, also when someone is sitting in that car. How badly each is crushed goes with the energy it has to take up, so the heavy one is damaged less, but no longer not at all: buses, lorries and the bulldozer now dent, lose lamps, glass and panels and can be written off against a wall like the cars, only at higher speeds (their bodies count as √tough times as stiff as a car, where it used to be the full factor). A vehicle struck off its middle is spun round.
- **Creatures in accidents** (since 1.20.8): whoever is run into is hit by weight as well, a player counting for some 85 kg, a cow 150, a horse 400 and a ravager a tonne. A person or a sheep hardly slows a car; a horse or a ravager stops a small one and wrecks its nose, an iron golem stands like a wall, and a lorry notices none of them. A low bonnet scoops a tall body up over itself, and from about 40 km/h into the windscreen, which breaks; an upright front (bus, lorry, blade) throws it down ahead, where the wheels go over it next with the weight of the vehicle, as they do over anything too small for the bumper to catch. Whoever survives gets up slowly (slowness, and nausea for a player), riders are thrown from their mounts, and the motorbike throws its own rider when it hits something heavy.
- **Bodies** (since 1.20.9): whoever a vehicle kills no longer vanishes in a puff of smoke. The body is thrown down the road with the speed the blow gave it, turns over in the air, hits the ground, slides to rest with a smear behind it and lies there as the creature it was (a player with their skin), in a pool of blood that spreads. One that comes down on a bonnet, a roof or a load bed rides there until the car brakes or turns from under it. One that lies in the road is run over by whatever comes next: each wheel flattens it further by the weight of the vehicle, until under a lorry nothing is left that holds together but a stain and a bone or two; a low car drags it a little way, and the bulldozer's blade shoves it along. Every blow draws blood in proportion. Bodies stop at vehicles and walls, lie for ten minutes, and are cleared away by hitting them. Drops and experience are as ever.
- **Torn apart** (since 1.20.10): a hit that throws someone at about 70 km/h or more is always fatal, whatever they wear, and the body no longer stays in one piece. From 70 km/h it loses a limb or two, from 100 km/h two to four of head, arms and legs, which fly off by themselves, land and lie where they fall, drawn as that creature's own head or limb, while the body is drawn without them and goes on bleeding from where they were. Pieces of flesh come away as well. Limbs and pieces are run over, flattened and carried on a bonnet like the body. This works for two-legged and four-legged creatures, villagers, golems and players; of other creatures only flesh comes away. Young animals and children are left whole. A body is no longer tinted red like a creature that is merely hurt.
- **Blood on the car and on the road** (since 1.20.11): whoever is hit leaves blood on the vehicle, the more the harder the hit: on the nose (or on the tail, reversing), and over the bonnet and the windscreen when the body comes up over them; a body lying on the car bleeds onto it. Wheels that go over a body or a limb, or through a fresh pool, turn red. Since 1.22.1 the blood that reaches the windscreen lies on the glass itself, in the driver's view: the wipers smear it and then clear the part they sweep in a few strokes, and what lies in the corners and along the edges beyond their reach stays until rain, water or the wash takes it. Rain washes it off slowly and driving through water at once, the tyres also wear clean on the road, and the workshop wash removes it. When a body is cleared away or its ten minutes are up, its pool stays on the road as a stain for another ten minutes, or about a minute in rain.
- **Struck vehicles and wreckage** (since 1.20.9): a vehicle that is run into is dented where it is hit, however heavy it is as a whole: the side of a bus struck by a car at 110 km/h is stove in as the car's own nose would be at 50, while the bus is shifted by under 3 m/s. Wreckage is stopped by the whole outline of a vehicle, not only by the square round its cabin, and what breaks off against something heavier falls back from it instead of flying on through.

## Golf Customs: the tuning workshop

Since 1.8.0 the Golf can be taken to a workshop and rebuilt, the way cars are in the customs shops of Los Santos.
Place a **Customs Workbench** (the red tool chest with the diagnostic laptop), park a Golf, a 944, a 190 E or a Ram within seven blocks of it
and use the workbench: the order sheet opens, with the car turning on the workshop floor. Whatever is picked out in
the list is shown on the car at once, and the four bars underneath show what it would do to top speed, acceleration,
braking and handling, in green for a gain and red for a loss. Nothing is fitted until it is bought; prices are in
emeralds, and creative players are served on the house. The workshop takes in the Golf, since 1.9.0 the Porsche 944,
since 1.10.0 the Mercedes-Benz 190 E and since 1.11.0 the Dodge Ram; the other vehicles are turned away.

The first line of the sheet is **Repair**: for a price that follows the state of the vehicle (2 to 48 emeralds, 1 for
a service of scraped paint and worn tyres or pads) the workshop beats out every dent, refits panels, glass, wheels
and sections that were torn off, mends the engine, resprays burnt paint and washes the car. A wreck is taken in as
long as it is not still burning or lying on its roof.

Since 1.17.0 the sheet has a **Tuning Packages** line under the paint: five ready-made builds that are previewed and
bought in one go. **Street** is a mild first stage, **Rally / Off-Road** raises and armours the car and fits lamps,
**Track** is everything for lap times, **Show** is paint, wheels and lights with no performance parts, and
**Sleeper** is a fast car that looks standard. Each is made up of what the vehicle on the floor is offered, and costs
what its parts cost one by one, less whatever of it is already fitted.

![The order sheet](docs/customs_menu.png)

| | Options |
| --- | --- |
| **Respray** | twenty colours, from Mars Red to Acid Green (dyes still work as before) |
| **Paint finish** | gloss, metallic, pearlescent, matte, chrome |
| **Livery** | twin racing stripes, offset stripe, rally side stripes with GTI 16V lettering, flames, chequered roof |
| **Front bumper** | standard, chin spoiler, one-piece sport bumper with fog lamps and carbon splitter, rally bar with four lamps that light with the main beam |
| **Rear bumper** | standard, sport valance, painted bumper over a finned carbon diffuser |
| **Side skirts** | none, sport skirts, wide-arch kit |
| **Spoiler** | none, roof spoiler, ducktail, carbon GT wing (more grip at speed, a little more drag) |
| **Bonnet** | standard, louvred vents, ram-air scoop |
| **Wheels** | standard alloys and five designs on low-profile tyres, in eight colours; big brakes show behind the spokes |
| **Window tint** | three depths of film |
| **Neon underglow** | seven colours, with their pool of light on the road |
| **Headlights** | halogen, xenon, rally yellow |
| **Engine** | four stages, up to +55 % torque |
| **Turbo** | two kits; boost needs revs and an open throttle, whistles as it spools and sneezes when you lift |
| **Exhaust** | sport, twin pipe, straight-through titanium (louder, and it pops and spits flame on the overrun) |
| **Transmission** | short shifter, sport and race gearboxes: faster shifts, shorter final drive |
| **Brakes** | three upgrades: more bite, less fade |
| **Suspension** | four set-ups: lower, flatter, more cornering grip |
| **Tyres** | sport, semi-slick, all-terrain |
| **Reinforcement** | braces and roll cages: the shell crushes less in a crash |
| **Horn** | sport air horn, truck horn, classic klaxon |

![Four Golfs out of the workshop](docs/customs_cars.png)

On the Porsche 944 and the Mercedes-Benz 190 E the same list applies, with parts made to each car's own shape: the splitters, the valance and the
diffuser go on under the standard nose and tail rather than replacing them, the wide-arch kit follows the wings,
the spoilers sit over the rear glass and on the tail or boot lid, and the alloys and brakes are sized to the car's
wheels. Paint finishes and xenon or yellow bulbs carry over to the 944's pop-up headlamps.

![The Porsche 944 S2, rendered offline from its mesh](docs/porsche_944.png)

![The Mercedes-Benz 190 E, rendered offline from its mesh](docs/mercedes_190e.png)

The Dodge Ram is an off-road truck, and its sheet reads differently:

| | On the Ram |
| --- | --- |
| **Front bumper** | bull bar, steel winch bumper, pre-runner bar with a sump guard and four lamps that light with the main beam |
| **Rear bumper** | tow hitch with a chromed step bar, steel recovery bumper |
| **Side steps** (for skirts) | chromed nerf bars, rock sliders with black fender flares |
| **Bed** (for the spoiler) | roll bar with lamps, hard tonneau cover, expedition rack with the spare wheel and fuel cans |
| **Suspension** | levelling kit, 3-inch and 5-inch lifts, long-travel desert kit: the body goes up, taller tyres come with it, and soft ground slows the truck less |
| **Tyres** | all-terrain, mud-terrain (better off the road, a little worse on it), street |
| **Exhaust** | cat-back sport, twin tailpipes, chromed stacks in the bed |
| **Wheels, engine, reinforcement** | off-road wheel names on mud-terrain tyres, stages for the 5.9 V8, skid plates and a cage |

A fifth bar on its sheet shows how it copes off the road.

![The Dodge Ram 1500, rendered offline from its mesh](docs/dodge_ram.png)

Since 1.12.0 the workshop takes in the rest of the fleet as well, each with parts of its own. Paint, finishes, window
tint, neon, engine stages named after each vehicle's own engine, brakes, reinforcement and repairs work on all of them.

| Vehicle | What its sheet holds |
| --- | --- |
| **Volvo 240 Estate** | the road-car list of the 190 E; the spoiler slot is its **Roof**: roof spoiler, roof rack, roof box |
| **Land Rover Defender 130** | the Ram's off-road list (bull bar, winch bumper, steps, lift kits, mud tyres); **Load Gear**: roll bar with lamps, cab roof rack with lamps, expedition rack; bonnet: louvred vents or a raised air intake (snorkel) |
| **Mercedes-Benz 814**, **KrAZ-256B** | chrome bull bar, bull bar with spot lamps, steel bumper; tow coupling or chevron underrun bar; side underrun rails; **Cab Roof**: sun visor with marker lamps, roof light bar, or both; twin chrome air horns; chrome wheel trims, polished alloys or black steel wheels, on the twin rear wheels and the KrAZ's third axle too; one, two or straight-through chrome stacks; **Body Livery**: haulage stripe, hazard chevrons, carbon panels, on the box or the tipper body; heavy-duty springs or a raised chassis; all-terrain or mud-terrain tyres |
| **Caterpillar D7G** | **Blade**: semi-U wings, a rock guard, or a U blade with both; **Ripper**: three shanks behind the drawbar; **Cab Guard**: forestry sweeps and screens, or **Killdozer Armour** (40 emeralds): cab, engine and tracks plated over in welded steel with vision slits and camera housings, after the armoured crawler of Granby, Colorado; three times as hard to crush; **Work Lamps**: a lamp bar on the canopy; a tall chrome stack; liveries: black hood, hazard chevrons, contractor stripes. Wheels, wheel colour, tyres, suspension and skirts are not offered: it runs on tracks |
| **Lancia Delta HF Integrale** | since 1.20.0: chin spoiler, carbon splitter, rally lamp bar or gravel bash bumper; sport valance, diffuser or steel rally bumper; **Skirts & Flaps**: sport skirts, wide arch kit, mud flaps, Group A arches and flaps; **Roof & Hatch**: roof spoiler, adjustable two-plane wing, ducktail, rally roof scoop; vented, ram-air or carbon bonnet; road and rally wheels down to slotted gravel steels; sport springs, tarmac coilovers, gravel long-travel or a Group A kit; tarmac, semi-slick and gravel tyres; liveries including tricolour flank stripes |
| **Ikarus 260** | since 1.20.0: chrome bull bar (with spot lamps), steel bumper or air dam; tow coupling, chevron underrun bar or roof ladder; **Side Fittings**: painted panels, chrome rails, mud flaps and arch trims; **Roof**: air-con pod, roof hatches, luggage rack; **Cab Top**: sun visor, marker lamp bar, driving lamps, long-arm mirrors; wheel trims, polished alloys or black steels; chrome tailpipe or rear stacks; lowered, firm or raised air ride; touring and all-terrain tyres; liveries: city two-tone, intercity stripes, coach sweep, chevrons, chequered beltline |
| **Honda CB750** | since 1.20.0: **Fairing**: bikini, half, number-board cowl, flyscreen; **Tail & Mudguard**: tail tidy, hugger, rack and grab rail; **Crash Protection**: engine bars, highway bar and pegs, belly pan and sliders; **Seat & Luggage**: cafe racer hump, king-and-queen seat, panniers, top box; **Handlebars**: clip-ons, ape hangers, flat-track bars; cast, wire-spoke or solid disc wheels; 4-into-1, twin megaphones, scrambler pipes or a race can; brakes; **Rear Shocks**; sport, race and dual-sport tyres; frame reinforcement; tank liveries. Sills and bonnet are not offered |
| **Car Trailer** | since 1.20.0 the workbench takes a trailer parked beside it: respray and paint finish; **Front Fittings**: spare wheel, tyre rack, toolbox; **Lamp Bar**: chrome bar, reflective light board, amber beacons; **Ramps**: chequer-plate or rubber-grip; **Deck**: full chequer deck, planks, tilt-bed frame; **Mudguards**: painted wrap, chequer-plate, stainless; wheels, rim colour, all-terrain and mud-terrain tyres; liveries; underglow |

None of the 1.12.0 work has been run in the game: it was checked only by compiling and by offline renders of the meshes.

![The Volvo 240 Estate, rendered offline from its mesh](docs/volvo_240.png)

![The Land Rover Defender 130, rendered offline from its mesh](docs/defender_130.png)

![The Mercedes-Benz 814, rendered offline from its mesh](docs/mercedes_814.png)

![The KrAZ-256B, rendered offline from its mesh](docs/kraz_256b.png)

![The Caterpillar D7G, rendered offline from its mesh](docs/cat_d7g.png)

The workshop comes with two more blocks to build it from: the **Workshop Bay Floor** tread plate and the lit
**Customs Neon Sign**. Everything fitted is saved with the car. Parts take the car's colour where they are painted,
bend with it in a crash, and go with the panel they are bolted to.

![The workbench](docs/customs_workbench.png)

## Village car shop and garage

Since 1.19.0 every village (plains, desert, savanna, snowy and taiga, each in its own materials) gets one **car shop** and one
**customization garage**, placed once per village wherever a plot is big enough.

- **Car shop**: a glazed showroom on a chequered tile floor with cars on display, a forecourt, a price board and a
  key cabinet behind the counter. The **Car Dealer**, in a suit and tie, stands at the desk: talk to him to open the
  showroom list and buy a vehicle for emeralds.
- **Garage**: a workshop bay behind a roller shutter with a Customs Workbench, tool chests, oil drums, stacks of
  tyres and cones out front. The **Garage Mechanic**, in overalls and a cap, sells fuel, spares and workshop
  equipment for emeralds, and his stock does not run out. Park a car in the bay to rebuild it at the workbench.

Both shopkeepers keep to their shop and cannot be hurt. Each has a spawn egg in creative mode.

The buildings come with nine new blocks, all craftable: **Car Shop Sign**, **Price Board**, **Key Cabinet**,
**Showroom Tile**, **Stack of Tyres** (place a tyre on a stack to raise it, up to three), **Tool Chest**,
**Oil Drum**, **Traffic Cone** and **Roller Shutter**.

![The car shop](docs/village_car_shop.png)

![The garage](docs/village_garage.png)

## Collision

Since 1.13.0 every vehicle collides by its own outline, measured from its model in slices half a block long: as wide
and as tall as the bodywork is at each point from tail to nose, and turned with the vehicle. Before, only a square
round the cabin was solid, with a few fixed-size feelers for the ends.

- **Walls and ceilings** stop the bonnet, the boot, a lorry's box or a blade where they really are, at their real
  width and height: a box lorry no longer fits under a three-block lintel, and a dozer's blade is wider than its body.
- **Creatures and players** can no longer stand inside a bonnet, a boot or a lorry's body: they are eased out.
- **Standing on a vehicle** (since 1.15.0): a bonnet, a roof, a boot lid and the floor of a load bed bear whoever
  stands on them. The bed of the Ram, the Defender and the tipper is entered over its sides (jump at them), which
  then hold you in; whoever is on board is carried along and turned with the vehicle as it drives, and is not run
  over by it.
- **Pointing**: any part of the vehicle can be used, struck or repaired, not just the cabin.
- With hitboxes shown (**F3+B**) the outline is drawn in orange beside the game's own square hitbox.

A single block in the way is still climbed, by all vehicles.

## The proving ground

Since 1.11.1 one command builds a test site, 224 blocks square, around whoever runs it:

```
/function golfgti:proving_ground
```

Stand where its middle should be, on flat ground, with a render distance of at least 8 chunks (the site is built
only where chunks are loaded) and operator rights or cheats on. It clears 14 blocks of air over the site and
replaces the ground under it, so use it in a flat world or somewhere you can spare.

![Plan of the proving ground](docs/proving_ground.png)

- **Crash lanes** (north): five lanes with 160 blocks of run-up and the distance to go marked every ten: a rigid
  wall, an offset barrier for half the nose, a pole, a marked place to park a second car and hit it, and a kerb
  that throws the car over into sand.
- **Braking strips**: one braking line, then road, dirt, gravel, sand, snow and ice side by side with the
  stopping distance marked off.
- **Handling**: a slalom, a moose test of offset cone gates, and a skid pad with two circles. Cones are fence
  posts: a car knocks them down instead of crashing.
- **Service**: a customs workshop with two workbenches and two fuel pumps.
- **Parking school** (south-west): parallel parking between parked cars along a kerb (a tight space, an easy one
  and one for a truck), bays to reverse into at 90 degrees with neighbours either side, angled bays, a brick garage
  to back into and a dead end for a three-point turn.
- **Off-road park** (south-east): mud, logs, alternating bumps, a shallow ford, a stepped hill, sand, gravel and
  a jump ramp.
- **Circuit**: a ten-block-wide track round the whole site with kerbed corners and a start line; lamps are let
  into the ground for night use.

## Race tracks

Since 1.18.0 two circuits are built by a command each, the way the proving ground is:

```
/function golfgti:race_track
/function golfgti:monza
```

Stand where the middle of the site should be, on flat ground, with operator rights or cheats on, and stay there
until the chat says it is built (about half a minute). A site is much larger than what is loaded round a player, so
the command keeps its chunks loaded and lays it in parts, then puts you in the pit lane. It clears 20 blocks of air
over the site and replaces the ground under it, so use a flat world or somewhere you can spare.

| | Site | Lap | |
| --- | --- | --- | --- |
| **Golf-Ring** | 576 x 384 | 1,353 blocks | the mod's own circuit: a fast first corner, esses, a hook, an infield loop, sweepers, a long right-hander and a chicane |
| **Monza** | 768 x 384 | 1,406 blocks | the Autodromo Nazionale Monza at about one block to four metres: Rettifilo, Curva Grande, Roggia, the Lesmos, Ascari, Parabolica |

![Plan of the Golf-Ring](docs/track_race_track.png)
![Plan of Monza](docs/track_monza.png)

Both are driven clockwise and have an eleven-block road with edge lines, red and white kerbs through the corners,
gravel traps on their outsides (gravel slows a car down), barriers a car cannot climb with tyre walls behind the
gravel, three-two-one boards before the corners that follow a straight, lamps in the verges for the night, corner
names on the grass and trees round about. Along the main straight are a pit lane with fifteen garages under a glazed
upper floor, race control, a twelve-place grid under a start gantry, and two stands.

![Grid, gantry and pits](docs/track_grid.png)

**Lap timing.** The start line is made of **Timing Line** blocks and two **Sector Marker** bands split the lap. A
vehicle with a driver that crosses the line starts a lap; crossing it again ends the lap and starts the next, with
the time and your best in the chat (to a twentieth of a second), and each sector marker shows a split above the
hotbar. Both blocks can be crafted (four from five grey concrete, a white or orange dye and redstone) and laid
across any road of your own, four deep so that a fast car cannot step over them in one tick.

Monza's layout is drawn from the shape of the circuit, not surveyed: the order, direction and proportions of its
corners and straights are the real ones, the chicanes are opened out to what an eleven-block road can turn, and it
is flat, as the real one very nearly is.

## The city

Since 1.21.0 a whole city to drive in is built by a command, the way the race tracks are:

```
/function golfgti:city
```

Stand where its middle should be, on flat ground, with operator rights or cheats on, and stay there until the chat
says it is built (well under a minute). It is 576 blocks square, clears 72 blocks of air over the site and replaces
the ground under it, so use a flat world or somewhere you can spare. When it is done you stand in a car park by the
roundabout among cars that are anybody's to take.

![Plan of the city](docs/city.png)

- **The Ring** is a dual carriageway round the whole city, 1,767 blocks to the lap: long straights past the
  towers, sweepers along the sea front, two river bridges. A **Timing Line** across it and two **Sector Markers**
  time your laps as on the circuits. Its grass median can be driven over, and streets join it all the way round.
- **The pass** climbs the hill in the north-west: 518 blocks from the Ring to the centre, through hairpins to a
  lookout twenty blocks up and down the other side, with rails where the ground falls away. It rises in half-block
  steps, which the cars take at speed without leaving the road.
- **The tunnel** goes straight through the same hill, 140 blocks under it, lit.
- **The centre** is a grid of two-lane streets between sixty glass towers whose windows are lit at night, with a
  roundabout round an obelisk, a park with a pond, zebra crossings at the junctions, street lamps and trees tall
  enough for the bus.
- **The old town** lies south of the river under tiled roofs. Five bridges cross the river; the two on Hill Street
  and West Bridge Street are humpbacked.
- **The harbour** has sheds, stacks of containers, a dump truck and a bulldozer, and a lighthouse on a mole where
  the river meets the sea. A beach with palms runs along the sea front.
- On Third Street stand a **filling station** with four pumps under a canopy, the **customs garage** with its
  workbench and the Garage Mechanic, and the **car shop** with the Car Dealer at his desk.

![The centre](docs/city_centre.png)

![The pass](docs/city_pass.png)

![The old town from the humpbacked bridge](docs/city_old_town.png)

![The centre at night](docs/city_night.png)

About thirty vehicles stand about the city, a bus at its stop and lorries in the harbour among them. Building the
city again in the same place replaces them and the two shopkeepers.

## The fleet

Since 1.4.0 the Golf has company, and since 1.5.0 each of the others is modelled on a real vehicle of the same years:
its length, width, height, wheelbase and track, its weight, its engine's torque curve, idle and red line, its gear
ratios, final drive, tyre size, tank and turning circle, and the details that make it recognisable. Every vehicle is
driven the same way and has the same ignition, gearbox, lights, fuel, damage, keys and head unit.

![The fleet](docs/fleet.png)

| Vehicle | Engine | Drive | Seats | Load slots | Recognisable by |
| --- | --- | --- | --- | --- | --- |
| Volkswagen Golf GTI Mk2 | 1.8 l, 112 PS | front | 4 | 27 | the original, modelled in full detail |
| Mercedes-Benz 190 E | 2.0 l, 122 PS | rear | 4 | 27 | since 1.10.0 modelled in detail inside and out; chrome radiator shell and star, ribbed tail lamps, grey lower cladding |
| Volvo 240 Estate | 2.3 l, 116 PS | rear | 4 | 45 | slashed grille, deep black bumpers, tall tail lamps, roof rails; since 1.12.0 modelled in detail inside and out: dashboard and dials, door cards, rear bench and load floor, running gear underneath |
| Porsche 944 S2 | 3.0 l, 211 PS | rear | 2 | 18 | since 1.9.0 modelled in detail inside and out; pop-up headlamps that rise with the dipped beam, flared arches, glass hatch |
| Dodge Ram 1500 (2000) | 5.9 l V8, 245 hp | all four | 2 | 36 | since 1.11.0 in place of the Toyota Hilux, modelled in detail inside and out: tall bonnet over dropped wings, chrome crosshair grille, stamped DODGE tailgate |
| Land Rover Defender 130 | 2.5 l turbodiesel, 107 PS | all four | 4 | 36 | flat panels, round lamps, white roof, spare wheel in the load bed; since 1.12.0 modelled in detail inside and out: hinges, vents and badges on the flat panels, a plain dashboard, the ladder frame and coil springs underneath |
| Mercedes-Benz 814 | 4.0 l turbodiesel, 136 PS | rear, twin wheels | 2 | 54 | black grille panel with the star, box body with a roller shutter; since 1.12.0 modelled in detail inside and out: a cab with its own dials, lettering on the box, chassis, tanks and leaf springs |
| KrAZ-256B | 14.9 l V8 diesel, 240 hp | 6x4 | 2 | 54 | long bonnet between separate wings, rock body; **R** raises it and tips the load; since 1.12.0 modelled in detail inside and out: painted steel dashboard, brown vinyl, air cleaner and bonnet latches, tipping gear, springs and tanks |
| Caterpillar D7G | 10.5 l diesel, 200 hp | tracks | 1 | 9 | three-speed gearbox, turns on the spot; under power it grinds down every breakable block in its way, walls and trees included, and climbs only the earth itself; **R** lowers the blade, which cuts shovel-diggable blocks too; since 1.12.0 modelled in detail: slatted radiator guard, engine doors, final drives, tanks on the fenders, ROPS frame, a worn blade with a bolted edge, and a platform with dials, a switch panel and levers |
| Mercedes-Benz 190 E Police | 2.3 l, 136 PS | rear | 4 | 27 | since 1.22.0: the 190 E as a patrol car, white with a blue band and POLICE on the doors, a red and blue light bar on the roof; **R** switches on the lights, and again the siren |
| Mercedes-Benz G 500 4x4² | 4.0 l V8 biturbo, 422 PS | all four, three locks | 5 | 36 | since 1.23.0: the upright box on portal axles and 22-inch wheels, carbon arch flares, indicators on the wing tops, the spare on the back door; built for the game's own terrain (see below); **R** locks the differentials one after another |

![Tipper body raised](docs/tipper.png)

What follows from the real figures: the 190 E and the Volvo are rear-wheel drive now, the KrAZ tops out a little
above 60 km/h and takes a wide circle, the bulldozer has three gears and does 10 km/h flat out, and the diesels idle
low, pull from low revs and use less fuel for their work. Rev counters and speedometers are scaled to each vehicle.

Since 1.6.0 their bodies are built the way the Golf's is: rounded sections with a shoulder and a crowned roof, noses and
tails bowed in plan, paint shaded per vertex, black rubbers round the glass, shut lines, and wheels with real depth
through which the brakes show.

Each has its own item and recipe. The lorries and the bulldozer are longer than their hitbox: you get in and hit them
at the cab, and only the cab stops other entities, as with the Golf's nose and tail. The blade obeys `mobGriefing`
and the driver's permission to change blocks, like everything else the cars knock down.

## Special vehicles

Since 1.22.0 the fleet has vehicles with equipment of their own, worked by the same key as the blade and the tipping
body (**R**). The first is a police car.

**Mercedes-Benz 190 E Police.** A 190 E with the 2.3 litre engine (136 PS), white with a blue band, and a light bar
on the roof: red on the driver's side, blue on the other. **R** steps through three states:

1. **Lights**: the two halves of the bar flash in turn, twice each, and throw their colour on the road round the
   car, strongly at night and faintly by day.
2. **Lights and siren**: the siren wails, and can be heard about a hundred blocks away. Holding the horn (**B**)
   changes it to a fast yelp for as long as it is held; the ordinary horn is silent meanwhile. Inside with the
   windows up it is quieter.
3. **Off.**

Getting out leaves the lights flashing and stops the siren. The light bar is part of the roof: it is crushed with
it, and goes with it if the roof is torn off. In everything else the car is a 190 E, and the workshop fits it with
the 190 E's parts. It has its own item and recipe
(a redstone lamp and a note block among the iron), the car dealer sells it, and one stands in the city's car park.

![The police car with its lights on at night](docs/police_car_night.png)

![The police car by day](docs/police_car.png)

## The off-roader: Mercedes-Benz G 500 4x4²

The rest of the fleet is at home on roads and on flat ground. On the terrain the game itself generates, three things
stop a vehicle: a block-high step taken at more than 43 km/h throws it into the air and onto its roof; on a hillside
of steps its nose meets the second step before its wheels have climbed the first, and the hill stops it like a wall;
and water kills the engine. The G 500 4x4² (`golfgti:g_wagon`) is built for exactly that ground: 4.0 l V8 biturbo,
422 PS, 3 t, permanent four-wheel drive on portal axles and 22-inch wheels.

- **Steps at speed.** Its long springs soak up a block-high step at anything up to 108 km/h. On a test strip it took
  one at about 100 km/h and went on accelerating; the Defender 130 hit the same step at 67 km/h, was thrown, and
  came out of it at walking pace.
- **Hillsides.** The nose rises with the front wheels, as far as its approach angle allows, so a terraced slope is
  climbed step after step instead of being run into. From a standing start at the foot of a snowy hill it was eight
  blocks up and twenty-six along in four seconds; the Defender stopped against the second step. A wall two blocks
  high still stops it, and so does a tree.
- **Ledges.** It climbs a block and a half in one go (a block with a slab or deep snow on it), where the others
  climb one block.
- **Water.** It wades 1.25 blocks deep with the engine running (the others drown at 0.9) and is held back far less
  by shallow water. Deeper than that it stops like any other.
- **Three differential locks** on the equipment key (**R**): centre, then rear as well, then all three, then open
  again. Open, a wheel hanging in the air costs traction; locked, the wheels that still stand on something carry
  the car, and loose ground gives a little more. The price is the real one: it turns wider with every lock that is
  in. Each switch on the dashboard lights as its lock goes in.
- **Axles that move.** Both axles are rigid, as on the real car, and are drawn as such: each rises, falls and swings
  about its middle as its two wheels ride the ground, with its springs, twin dampers and portal gear cases, and the
  wheels lean with it. Wheel travel is nearly twice that of the rest of the fleet.
- A lamp bar over the windscreen comes on with main beam. Five seats, a load bay, the spare in its stainless cover
  on the back door, side pipes ahead of the rear wheels.

The workshop takes it in as an off-roader (bull bars, winch bumper, steps and flares, a raised air intake, lift kits,
mud tyres, armour, engine stages) and has a roof rack for it, bare or with lamps, where a pickup has its bed. It has
its own item and recipe, and the car dealer sells it for 96 emeralds.

![The G 500 4x4²](docs/g_500_4x4.png)

![Climbing a terraced hillside at 45 km/h](docs/g_500_4x4_climb.png)

## The winch

Since 1.24.0 an off-roader that is stuck can pull itself out. The G 500 4x4² carries a winch in its front bumper
as standard; the Dodge Ram and the Defender 130 get theirs with the workshop's **Winch Bumper**, which until now was
only for show. A winch goes with its bumper if that is torn off.

Look at a block ahead of the car, up to 32 blocks away, and press **;** : the line is hooked on there and the drum
starts to reel in by itself, at two blocks a second, engine running or not. Press **;** again to let go; it lets go
by itself when the bumper has reached the hook.

- **Over a ledge.** Pulled against a face the wheels cannot climb, the car is hauled up it, as high as the hook
  itself, and on over the top. Hook onto a tree or a rock that stands on the higher ground and a two-block or
  three-block face is no longer the end of the road. Hooked onto the edge itself, it climbs up to that edge.
- **Out of water and soft ground.** The winch does not need the engine, so a car drowned in a river is dragged
  across the bed and up the bank.
- The nose is swung round to face the hook as the line comes in, and you can drive with it: the line only ever
  pulls, it never holds the car back.
- It will not climb a tree: at a hook with nothing but more trunk or cliff above it, the car stops.

![Winching up a two-block ledge](docs/winch.png)

## Off-road driving

Since 1.25.0 soft ground is soft, and the off-roaders have the gear for it. The G 500 4x4², the Defender 130 and the
Dodge Ram have all of what follows; what each key does is shown over the dials (LOW, HDC, LOCK, SOFT TYRES, WINCH,
BOGGED).

**Mud and deep snow.** Mud, powder snow, snow lying four layers deep or more and soul sand give way under a
vehicle. One that crosses at speed (above 14 km/h) stays on top. One that crawls sinks slowly, and one that is given
the throttle from a standstill digs itself in within a second or two: it is drawn lower, held back by up to nine
tenths of its weight, and loses half its traction through its open differentials. A parked vehicle stays as it is.
Mud is now a surface of its own (it used to count as road). What gets a vehicle out:

- **Tyre pressure** (**-**, at a standstill): soft tyres sink about half as deep and find a quarter more traction
  on loose ground. On a hard road they squirm above 43 km/h and roll heavily, so pump them up again.
- **Differential locks** (the G, **R**): every lock that is in gives back a third of the traction lost.
- **Low range** (**'**, below 10 km/h): the transfer case multiplies every gear by 2.7 to 3.3, so the engine can
  pull against the drag instead of bogging down, and top speed falls to match.
- **The winch**, on a tree, a rock or another vehicle.

From a standstill in mud, with nothing engaged, the Golf, the Defender and the G all dug in and stopped within
four blocks. The G then crawled out on three locks, the Defender on soft tyres.

**Descent control** (**'** once more in low range): off the pedals, the vehicle holds a walking pace, 8 km/h, on its
brakes downhill and on its engine on the level, and lets its wheels down ledges of up to two blocks instead of
dropping off them. Down the test hillside it took six blocks of height at a steady two blocks a second.

**Winching another vehicle.** Look at a vehicle instead of a block and the hook goes onto its nearer end. A winch
pulls both ends together and the lighter one gives: your vehicle drags in anything no heavier than itself and,
with the handbrake on, anything up to three times its weight; otherwise, or if someone is at the other wheel, it is
you that is drawn to it. A vehicle on its roof is rolled back onto its wheels as the line comes taut, one that is
bogged comes out of the mud, and one below a bank is hauled up it. In testing the G, braced on its handbrake,
dragged a box lorry sunk to its axles thirteen blocks out of a bog, and righted a Defender lying on its roof.

![A lorry winched out of the mud](docs/winch_recovery.png)

## Rally stages

```
/function golfgti:rally_stage     Pine Ridge
/function golfgti:desert_stage    Dune Sea
```

Two stages are built like the race tracks, by a command from where the middle should be, and are everything the
circuits are not: a seven-block loose road that climbs and falls, with nothing beside it but trees or sand.

| | Site | Start to finish | |
| --- | --- | --- | --- |
| **Pine Ridge** (since 1.24.0) | 384 x 384 | 997 blocks | gravel through spruces that stand at the road's edge: a ford, nine blocks up a hill by three hairpins, a jump on the ridge, esses and a long descent |
| **Dune Sea** (since 1.26.0) | 480 x 288 | 1,022 blocks | packed dirt over dunes, cacti and sandstone outcrops: long sweepers taken flat, a hairpin, and two crests that are jumps, the second on a straight of 275 blocks |

![Plan of Pine Ridge](docs/track_rally_stage.png)
![Plan of Dune Sea](docs/track_desert_stage.png)

The hills are made for the cars. A block-high step throws a car that takes it at speed, so the road never rises by
more than half a block at a time, on slabs, with at least four blocks between one rise and the next; a jump is a
ramp of one block with a drop of a block and a half behind it. The slabs lie on the road's own surface and the cars
read that, so a whole stage is loose going: the Lancia Delta is at home on it, and anything else slides. Dune Sea's
dirt is much the faster surface. Straw bales mark the outside of the tight corners; nothing else will stop you.

**Rally mode** (since 1.26.0). A stage is driven once, from its start arch to a flying finish under a second arch
short of the start, against the clock:

- Stop on the green **Stage Start** blocks. The stage's name and its record come up, then three, two, one, go.
  Leaving before "go" adds ten seconds.
- **Pace notes.** Every corner, jump and water splash is read out a few seconds before you reach it, with the
  distance: "50 · RIGHT 3", "80 · HAIRPIN LEFT", and two that follow closely as one, "40 · RIGHT 4 → WATER".
  Corners are graded by their radius from 1 (tightest) to 6 (flat out); the notes are called earlier the faster
  you go.
- Two sector markers give splits. Crossing the yellow and black **Stage Finish** blocks stops the clock; you do
  not have to stop.
- **Best times are kept with the world**, for every player on every stage. Your time is shown with your best and
  the record and its holder, and a new record is announced to everybody.
- To give up a run, stop on the start line again.

Both blocks can be crafted (four from five grey concrete, lime or yellow dye and redstone) and laid across a road
of your own, four deep: any start and finish make a stage, named by where its start is. Pace notes come only with
the stages the commands build.

![The start arch](docs/rally_start.png)

![On the ridge, the jump ahead](docs/rally_jump.png)

![Dune Sea](docs/rally_desert.png)

**Rally fittings for the road cars** (since 1.26.0). The workshop fits the Golf, the 190 E (and the police car),
the 944 and the Volvo with what a gravel stage asks for, each as a further option of a slot they already had:

- **Rally Mud Flaps** (side skirts), behind all four wheels.
- **Rally Lamp Pod** (bonnet): four lamps on a bar across the front of the bonnet, which burn with the main beam
  and lift with the bonnet.
- **A roll cage you can see.** The reinforcement slot's Half Cage and Full Roll Cage were only numbers; they are
  now welded into the cabin: the main hoop with its diagonal and stays, and for the full cage legs up the screen
  pillars, roof rails, a bar over the screen and door bars. The Lancia Delta gets its cage too.

![Lamp pods, mud flaps and cages on the Golf and the 190 E](docs/rally_fittings.png)

## Controls

| Action | Default key |
| --- | --- |
| Get in / open the boot | Use / sneak + use |
| Get out | Sneak |
| Accelerate / brake | Forward / back |
| Steer | Left / right |
| Handbrake lever (toggle); rock an overturned car back onto its wheels | Jump |
| Ignition | I |
| Change gear | Look at the gear lever, hold **Attack** (left mouse) and move the mouse |
| Shift assist on/off | M |
| Light switch (off → side → dipped) | H |
| Main beam | J |
| Indicate left / right | , / . |
| Hazard lights | N |
| Horn | B |
| Vehicle equipment: lower the blade, tip the body, emergency lights and siren, differential locks | R |
| Winch: hook the line onto the block or vehicle you are looking at, or release it | ; |
| Transfer case: high range, low range, low range with descent control | ' |
| Tyre pressure: let down for soft ground, pumped up for the road | - |
| Wipers | Y |
| Head unit | Z |
| Seat belt (any seat) | O |
| Wind your own side window up / down (any seat) | V |
| Clutch pedal / manual clutch on/off | G / K |

All car keys can be rebound under *Options → Controls → Golf GTI Mk2*.

To set off: get in, press **I**, release the handbrake with **Jump**, put the lever into first and accelerate. With shift assist on (**M**) the gearbox changes by itself, and holding *back* at a standstill selects reverse.

**Changing gear** is done by hand, from the driver's seat in first person: look down at the gear lever (the knob lights up), hold the left mouse button and move the mouse. While you hold the lever the mouse moves it through the H-gate instead of turning your head: sideways along the neutral row, forwards or backwards into a gear. First and second are on the driver's side, third and fourth in the middle, fifth away from the driver and forwards; reverse is beyond first, against a spring, and forwards. Let go and the lever stays in its gear, or springs back to the middle of neutral. The box refuses a gear that would over-rev the engine or reverse while rolling forwards, and with the manual clutch on it grinds until the pedal is down.

**Mirrors**: seen from inside the car in first person, both door mirrors and the rear-view mirror show what is behind, as true reflections for wherever your head is. One mirror is redrawn per frame, and only those in view, so they cost about one extra pass over the world; they fall back to a painted reflection in third person, from outside, and with *Fabulous!* graphics.

## Items

- **Golf GTI Mk2** — use on the ground to park a car. Crafted from iron ingots, a glass pane, iron blocks, a piston, leather and a redstone block. Punch the car (or hit it once in creative) to pick it up again.
- **Fuel Canister** — use on the car for 10 l. Crafted from an iron nugget, coal or charcoal and blaze powder (makes two).
- **Fuel Pump** (block) — park beside it with the engine off and use the pump: 5 l per use into the nearest car within reach of the hose. Crafted from iron ingots, glass, a bucket and a redstone block.
- **Car Key** — use a blank key on a car to claim it and have the key cut; from then on that key locks and unlocks it. A locked car cannot be entered and its boot stays shut. Only the owner can have further keys cut. Crafted from an iron nugget and an iron ingot.
- **Jack** and **Spare Wheel** — with a jack in your inventory, use a spare wheel on a standing, empty car to replace a lost wheel or a flat tyre. Jack: iron ingots and redstone; wheel: leather round an iron ingot.
- **Set of Tyres** — with a jack: new tyres all round, which clears the wear and any flats. Four leather.
- **Brake Pads** — pads now wear with braking and worn ones lengthen the stopping distance (up to half the braking is lost); a new set restores it. Coal and iron nuggets (makes two).
- **Coolant** — seals a burst radiator and brings the temperature down. Lapis lazuli and a water bucket.
- **Dyes** — use on the car to respray it.
- **Iron ingots** — use on a damaged car; each one beats out a quarter of the crush and restores a quarter of the engine.

## Crash damage

A crash is measured by the speed the collision takes out of the car and by where it lands on the body.

- **Crushing**: the front and rear corners, both sides and the roof deform separately, and the bodywork visibly folds, buckles and scuffs where it was hit. About 30 km/h into a wall dents the nose, 50 km/h breaks the headlamps, 80 km/h or more writes the front off, and far beyond that the whole shell folds.
- **Parts that come off**: bonnet, bumpers, front doors, tailgate and wheels are torn off by hard hits and fly, bounce and roll away as wreckage, leaving the engine bay, crash bars and door openings exposed. Shards of paint, steel and glass and showers of sparks are thrown in the direction of travel. Wreckage stays in the road as a solid obstacle for twenty minutes: it can be stood on and shoved along, a car knocks it aside, and using it (right click) picks it up for iron nuggets.
- **Rollovers**: tripped sideways the car rolls over; stopped dead from high speed the tail comes up and over; a block-high rock or ledge taken above about 45 km/h is no longer climbed but launches the car into a tumble. It rolls for as long as it is still travelling, scrapes along on its bodywork and comes to rest on its wheels or its roof, which is crushed a little more by every landing. Use the car, or press **Jump** from inside, to heave an overturned car back onto its wheels.
- **Parts that break**: headlamps and tail lamps stop working on the side that was hit, windows crack and then fall out, tyres puncture, the radiator bursts (steam, then an engine that overheats and seizes if you keep driving), the fuel tank leaks.
- **Fire and explosion**: the harder the hit, the likelier the engine bay catches fire. The fire spreads over the whole car, blackens the paint, burns the occupants and anybody standing next to it, and after a while reaches the fuel tank: the car explodes, throws its panels and wheels clear and is left as a burnt-out shell worth three iron ingots. An empty tank cannot explode. Water, rain eventually, or a water bucket puts the fire out. The blast breaks blocks only if the `mobGriefing` game rule allows it and never starts block fires.
- **How it drives afterwards**: a hurt engine loses power, misfires, smokes and needs several attempts to start; bent suspension, flat tyres and missing wheels pull the car to one side, add drag and cost grip. An overturned car stalls.
- **Other cars and blasts**: a parked car that is hit takes the opposite damage and is shunted away, and an explosion nearby (TNT, a creeper, another car) batters the side facing it.

## Torn apart

Since 1.7.0 the Golf's shell itself comes apart, in three sections: the **front clip** (wings, engine bay and nose,
ahead of the bulkhead), the **rear clip** (back seat, boot and tail, behind the doors) and the **roof** with its
pillars and windscreen. A section that tears off takes with it whatever is still bolted to it (bonnet, bumper, hatch,
wheels, exhaust), keeps the crush it had, flies on as wreckage, and lies in the road as an obstacle that other cars
hit or shove along. What is left can lose all three and be nothing but a floor, two doors and the front seats.

![The sections the Golf can lose](docs/torn_sections.png)

Since 1.14.0 the sections no longer part along ruled lines. The shell rips along a ragged, slanted line that wanders
round the body, the sheet metal is left curled at the edge, and no two Golfs tear alike (each car tears one of six
ways, and its wreckage shows the matching edge). Glass panes go whole with one section. Custom bumpers, bonnets and
spoilers are kept on the wreckage.

![A ragged tear behind the doors](docs/torn_ragged.png)

| What happens | What it takes |
| --- | --- |
| Front clip torn off | a head-on hit at about 100 km/h, or at 55 km/h into a nose that is already a write-off |
| Rear clip torn off | the same from behind, or a broadside at about 70 km/h into something solid, which breaks the car's back |
| Roof peeled off | another blow to a roof that is already flat, in a rollover or under a hammer |
| Everything at once | any hit above 160 km/h |
| A section blown off | TNT or a creeper close by takes the end facing it or lifts the roof; the car's own fuel explosion usually opens it up |

![A front clip torn off against a wall](docs/torn_front.png)

Since 1.16.0 a panel that is crushed far enough also breaks open where it stands, well before a section comes away.
Each of the seven crush zones (the two wings, the two rear quarters, the two flanks and the roof) opens once when it
is about half crushed and a second time when it is nearly flat, and the openings are of four kinds:

- a **split** across a crease, lens-shaped, often running on into two cracks at one end;
- a **ploughed strip**: two cracks running apart from where the sheet first gave, with the metal between them pushed
  up in pleats at the wide end;
- a **punched hole** with cracks out from its middle and the triangular tongues between them bent in or out;
- a **parted seam**: a long narrow gap with a scalloped edge, along a sill or behind a wheel arch.

The torn sheet is painted on one side and bare steel on the other, what lies under the skin opens with it, and where
a section has come off a few strands of the wiring loom hang out of both sides of the tear. Which kinds a car gets,
and where, goes with the way it tears, so again no two Golfs break alike.

![Splits, a ploughed strip and punched holes in a rear quarter and the roof](docs/ruptures.png)

The shapes follow what is described for thin ductile sheet and for car bodies, not measurements of a crashed Golf:
sheet forced sideways tears along two diverging cracks with the strip between folding like a concertina, and sheet
forced through from one face tears into petals ([Tallinen and Mahadevan 2011](https://doi.org/10.1103/physrevlett.107.245502),
[Wierzbicki, Trauth and Atkins 1998](https://doi.org/10.1115/1.2791943)); body shells that come apart do so at
spot-welded joints near the pillars, the welds pulled out of the sheet
([a collision investigator's account, 1998](https://www.tarorigin.com/ARnews/ARnews9-98/0192.html)), and halves can
stay joined by the wiring harness ([MotorTrend on a Cayenne split behind the rear doors](https://www.motortrend.com/news/porsche-cayenne-snaps-in-half-in-wild-crash)).

Without its front the car has no engine and will not start again; without its rear it has no fuel tank, no boot and
no back seat, and whoever sat there is thrown out with the luggage. Iron ingots still beat out dents but cannot bring
a section back: an **iron block** welds on one missing section at a time, front first, with everything that belongs
on it.

More ways to wreck it:

- **Tools.** In survival, a pickaxe, axe, shovel, hoe or mace is a hammer: on the side where the blows land, lamps and
  glass go first, then each blow dents the metal, the mirror is knocked off, and a panel beaten far enough comes away.
  From on top of the car the blows flatten the roof. A sword or shears let the air out of the nearest tyre. Bare
  hands still pack the car up as before.
- **Mobs** that attack the car dent the side they hit instead of wearing it down to an item.
- **Arrows and tridents** go through the glass on the side they come from.
- **Lightning** burns out the electrics and the lamps, scorches the paint and sets light to the fuel.

Since 1.16.1 wreckage scatters instead of dropping where it came off: each piece leaves at its own speed and a
little off the common line, slides on after it lands, and when the car was struck (by another vehicle or a blast)
goes the way the blow went rather than towards it. This applies to the wreckage of every vehicle.

Since 1.17.0 the Porsche 944 comes apart the same way as the Golf: its nose tears off ahead of the doors with the
pop-up headlamps shut in it, its tail behind them with the glass hatch and the tank, and its roof at the waist, all
along the same ragged lines, with the same splits, ploughed strips and punched holes in crushed panels.

![The 944 with its nose, tail and roof torn off, and with split arches](docs/porsche_944_torn.png)

The tearing applies to the Golf and the 944 only; the other vehicles keep their panels, wheels and glass as before.

## Wear, weather and seat belts

- **Seat belts**: every occupant fastens their own belt with **O**; a red lamp above the dials shows while yours is undone, and the fastened belt is drawn across the seat. In a heavy crash or a roll, unbelted occupants take the full injury and are usually thrown out of the car; belted ones stay in their seats, also upside down, and take about a third of it. Belts are saved with the car.
- **Manual clutch** (**K** to switch on, **G** is the pedal): the engine stalls if the clutch comes up badly, and a car rolling in gear with a dead engine fires up when the clutch is let in (bump start).
- **Suspension and surfaces**: each wheel follows the ground, so the body leans with one side on a kerb. Loose ground throws up dust and clods, locked or spinning tyres leave skid marks and smoke, and wet roads throw spray.
- **Wear**: tyres wear with sliding and wheelspin, brakes fade when hot, and a holed radiator lets the engine overheat (steam from the bonnet, needle in the red) until it cuts out. Warning lamps for charge, fuel, tyres and the belt sit with the dials.
- **Loose parts**: a bonnet with a broken catch lifts in the wind, loose doors swing open in corners, and both can tear off.
- **Back doors** (since 1.15.0): on the 190 E, the Volvo and the Defender the rear doors are doors like the front
  ones, with their glass, trim and handles: a blow to the side springs their catches so that they swing in corners, a
  harder one or a tool tears them off as wreckage, and they are refitted when that side is repaired.
- **Mirrors** (since 1.15.0): the door mirror housings of the 944, the 190 E, the Volvo, the Ram and the Defender
  are in the body colour, also on a door that has come off. The lorries keep their black ones.

![A back door of the 190 E swung open](docs/rear_doors.png)

- **Dirt**: mud builds up on the lower body on loose ground and washes off in the rain.

![wipers](docs/wipers.png)
![gear lever](docs/gear_lever.png)
![mirrors](docs/mirrors.png)
![head unit](docs/head_unit.png)
![fuel pump](docs/fuel_pump.png)
![warning lamps](docs/warning_lamps.png)
![kerb](docs/kerb.png)

## Rain and wipers

Rain stays outside the car: it falls onto the roof, not through the cabin, and there are no splashes on the ground under it. Out in the rain the windscreen gathers drops and a film of water, faster the faster you drive, until it is hard to see through. The wipers (**Y**) clear the part of the glass the blades sweep on every pass, and the drops start to gather there again; the corners the blades do not reach stay wet. When the rain stops, or under a roof, the glass dries by itself in about ten seconds.

## Head unit

Press **Z** in any seat to open the head unit. It plays your own music: put `.mp3`, `.ogg` (Vorbis) or `.wav` files into the `golfgti/tracks` folder inside the game directory (the head unit has a button that opens it) and press *Rescan*. Pick a track from the list, skip back and forth, stop, and set the volume; when a track ends the next one starts.

The music is heard inside the car and, more quietly, by anybody standing near it. On a server other players hear the track straight away if they have a file of the same name in their own folder; if not, the file is sent to them (see below). MP3 files are decoded by the bundled JLayer 1.0.1 library (LGPL), which ships inside the mod jar as a separate jar (see `THIRD_PARTY_NOTICES.md`).

Tracks in a folder of their own inside `golfgti/tracks` form a **playlist**; the button at the bottom of the head unit steps through them, and next, previous and the automatic move to the next track stay within the playlist of what is playing. **Shuffle** picks the next track at random. The bar under the title shows how far through the track you are; click on it to jump there. The position is kept on the server, so everybody hears the same part of the track and somebody who walks up later joins in at the right place.

If a player near the car does not have the file, it is **sent to them** from the player who chose it, through the server (files up to 16 MB), and lands in their `golfgti/tracks/shared` folder. Only audio files (`.mp3`, `.ogg`, `.wav`) are accepted, and only for a track that a car near the asker is playing.

## Cabin acoustics

Under a roof and with walls most of the way round, as in a tunnel or a garage, the car's own sounds (engine, tyres, horn, stereo) come back off them as an echo that is longer the bigger the space is. A door window wound down (**V**) opens the cabin to the outside as a broken one does. With the silencer hanging off or gone, the engine barks unevenly straight out of the downpipe.

What you hear depends on where you are listening from. Sitting inside with the doors shut and the glass in, the engine, tyres, wind and the world outside lose most of their treble and come through as a dull drone, with a separate interior engine note and a cabin boom that rises with speed; opening the throttle lets more induction roar in. Switches, the belt buckle and the head unit stay clear. Broken glass, missing or loose doors and a crushed roof let the outside back in. From outside, or from the third-person camera, the engine has its full bark, and a head unit playing in a closed car is mostly bass coming through the panels.

## Languages

English and Russian.

## Building

Requires JDK 21.

```
./gradlew build
```

The mod jar is written to `build/libs/`. It needs Fabric Loader and Fabric API for Minecraft 1.21.1.

Built jars are not kept in the repository. Download one from the [Releases](https://github.com/Egoeistitch95/kfclkhfr/releases)
page, or from the `golf-gti-mod` artifact of a GitHub Actions run.

To cut a release, set `mod_version` in `gradle.properties`, commit, then push a tag with the same number:

```
git tag v1.26.0 && git push origin v1.26.0
```

The release workflow refuses a tag that differs from `mod_version`, builds the mod and attaches the jar to a new GitHub Release.

## Regenerating the assets

The model, textures, HUD art, village structures and sounds are generated by scripts in `tools/`, not drawn by hand.
`tools/regen_all.py` runs them in dependency order with the Python you start it with:

```
python3 -m venv .venv && . .venv/bin/activate
pip install -r tools/requirements.txt      # numpy and pillow, pinned; the sounds also need ffmpeg with libvorbis
python tools/regen_all.py --list           # the steps and what each writes
python tools/regen_all.py                  # everything except the sounds
python tools/regen_all.py --only fleet,customs
python tools/regen_all.py --sounds         # everything, including the ffmpeg sound steps
python tools/regen_all.py --check          # regenerate, then fail if git shows changes under src/
```

CI runs `--check` in the `generated-assets` job, so a change to a generator needs its regenerated output committed
with it. The sound steps are left out of `--check` because the Ogg encoder's output differs between ffmpeg builds.
Some committed images and meshes predate the current scripts and are listed in `KNOWN_STALE` in `tools/regen_all.py`;
`--check` ignores those until they are regenerated.

The Golf's seat, axle and exhaust positions in `VehicleSpec.golf()` mirror the dimensions at the top of `tools/gen_assets.py`; change both together.

The rest of the fleet comes from `python3 tools/gen_fleet.py`: one mesh per vehicle, the shared `fleet.png` atlas and
paint mask, item icons, item models, recipes, the names in the language files, and `data/golfgti/fleet.json`, which
`VehicleSpec` reads for each vehicle's dimensions and drivetrain. To add a vehicle, add an entry to `FLEET` there.

This is an unofficial fan project and is not affiliated with Volkswagen AG.
