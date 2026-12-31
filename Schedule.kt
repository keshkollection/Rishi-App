package com.rishi.neetos

import java.time.LocalDate

internal class Week(val start: LocalDate, val title: String, val physics: String, val chemistry: String, val biology: String) {
    val text get() = "Physics: $physics\n\nChemistry: $chemistry\n\nBiology: $biology"
}

private fun w(m: Int, d: Int, title: String, p: String, c: String, b: String) = Week(LocalDate.of(2027, m, d), title, p, c, b)

internal val weeks = listOf(
    w(1, 1, "1-7 Jan", "Units & Dimensions, Dual Nature, Atoms. Revise Electrostatics, Capacitors", "Mole Concept, Redox, Periodic Table, Chemical Bonding, Coordination Compounds (mock extra)", "Living World, Biological Classification, Plant Kingdom"),
    w(1, 8, "8-15 Jan", "Nuclei, Semiconductors, Straight Line Motion. Revise Current, Moving Charges", "Atomic Structure, GOC, Hydrocarbons", "Morphology, Anatomy of Flowering Plants"),
    w(1, 16, "16-23 Jan", "Motion in a Plane, Gravitation. Revise Magnetism & Matter, EMI, AC", "Solutions, Electrochemistry, Kinetics, d & f Block, Coordination", "Cell, Biomolecules, Cell Cycle"),
    w(1, 24, "24-31 Jan", "Thermal Properties, KTG, Thermodynamics, Work Energy Power (selected)", "Haloalkanes, Alcohols, Aldehydes & Acids, Amines, Thermodynamics", "Photosynthesis, Respiration, Plant Growth, 11th Botany revision"),
    w(2, 1, "1-7 Feb", "Laws of Motion, Rotational Motion", "Chemical & Ionic Equilibrium", "Animal Kingdom, Structural Organisation, Breathing, Body Fluids, Excretion"),
    w(2, 8, "8-14 Feb", "Solids, Fluids", "p-Block Elements", "Locomotion, Neural Control, Chemical Coordination, Flower Reproduction, Human Reproduction, Reproductive Health"),
    w(2, 15, "15-21 Feb", "Oscillations, Waves", "Biomolecules", "Inheritance, Molecular Basis, Evolution, Health & Disease, Microbes"),
    w(2, 22, "22-28 Feb", "EM Waves, Ray Optics, Wave Optics", "Purification of Organic Compounds, Practical Chemistry", "Biotechnology (both), Organisms & Populations, Ecosystem, Biodiversity")
) + listOf(3, 4).flatMap { m ->
    val round = if (m == 3) "Revision 1" else "Revision 2"
    listOf(
        w(m, 1, "$round · Week 1", "Units, Kinematics, Laws of Motion, Work Energy Power, Rotation", "Mole Concept, Atomic Structure, Periodic Table, Bonding, Thermodynamics, Equilibrium", "Living World to Animal Kingdom, Morphology, Anatomy, Structural Organisation"),
        w(m, 8, "$round · Week 2", "Gravitation, Solids, Fluids, Thermal, KTG, Thermodynamics, Oscillations, Waves", "Redox, Solutions, Electrochemistry, Kinetics", "Cell, Biomolecules, Cell Cycle, Plant Physiology"),
        w(m, 15, "$round · Week 3", "Electrostatics to AC, EM Waves", "p-Block, d & f Block, Coordination, Practical Chemistry", "Human Physiology, Reproduction, Reproductive Health"),
        w(m, 22, "$round · Week 4", "Optics, Dual Nature, Atoms, Nuclei, Semiconductors", "GOC, Purification, Hydrocarbons to Amines, Biomolecules", "Genetics, Evolution, Health, Microbes, Biotech, Ecology")
    )
}

internal fun thisWeek(): Week = weeks.lastOrNull { it.start <= LocalDate.now() } ?: weeks.first()
